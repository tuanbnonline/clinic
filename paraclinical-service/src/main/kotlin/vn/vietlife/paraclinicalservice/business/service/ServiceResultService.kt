package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.integration.pacs.client.PacsFeignClient
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultRequest
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultRes
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultHeaderRepository
import vn.vietlife.paraclinicalservice.constant.ParaclinicalAction
import vn.vietlife.paraclinicalservice.constant.ServiceTypeCode
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.common.OutpatientClient
import java.time.LocalDateTime
import java.util.*

@Service
class ServiceResultService(
    private val serviceResultFunctionTestService: ServiceResultFunctionTestService,
    private val requestUtils: RequestUtils,
    private val serviceResultHeaderRepository: ServiceResultHeaderRepository,
    private val serviceResultRadiologyService: ServiceResultRadiologyService,
    private val outpatientClient: OutpatientClient,
    private val serviceResultHeaderService: ServiceResultHeaderService,
    private val serviceProcessService: ServiceProcessService,
    private val clsMaterialsUsedService: ClsMaterialsUsedService,
    private val pacsFeignClient: PacsFeignClient

) {

    @Transactional
    fun save(
        serviceTypeCode: String,
        registerServiceId: UUID,
        serviceResultRequest: ServiceResultRequest?,
        attachFiles: List<MultipartFile>?
    ): ServiceResultRes {
        try {
//            val serviceResultHeaderStatus = when (serviceResultRequest?.registerServiceStatus) {
//                RegisterServiceStatus.PENDING_EXECUTION -> ClsServiceResultHeaderStatus.PROCESSING
//                RegisterServiceStatus.EXECUTING -> ClsServiceResultHeaderStatus.PENDING_CONFIRMATION
//                RegisterServiceStatus.PENDING_CONFIRMATION -> ClsServiceResultHeaderStatus.PENDING_RESULT
//                RegisterServiceStatus.PENDING_RESULT -> ClsServiceResultHeaderStatus.COMPLETE
//                else -> null
//            }
            val registerServiceStatus = serviceResultRequest?.registerServiceStatus
            val isTemp = serviceResultRequest?.flagCheckSaveTemporary
            val action = serviceResultRequest?.action

            val serviceResultHeaderStatusMapping = mapOf(
                ParaclinicalAction.SAVE_TEMPORARY to ClsServiceResultHeaderStatus.PROCESSING,
                ParaclinicalAction.EXECUTED to ClsServiceResultHeaderStatus.PROCESSING,
                ParaclinicalAction.SAVE to ClsServiceResultHeaderStatus.PENDING_CONFIRMATION,
                ParaclinicalAction.CONFIRM to ClsServiceResultHeaderStatus.PENDING_RESULT,
                ParaclinicalAction.RELEASE_RESULT to ClsServiceResultHeaderStatus.COMPLETE
            )
            val serviceResultHeaderStatusUpdate: ClsServiceResultHeaderStatus? =
                serviceResultHeaderStatusMapping[action]

            val serviceResultHeader = serviceResultRequest?.registerServiceId?.let {
                serviceResultHeaderRepository.findByRegisterServiceIdAndIsDeletedAndIsActive(
                    it, false, true
                )
            }

// Nếu đã tồn tại → cập nhật
            val resultHeader = if (serviceResultHeader != null) {
                serviceResultHeader.apply {
                    conclusion = serviceResultRequest.summaryResult
                    description = serviceResultRequest.description
                    instructions = serviceResultRequest.instructions
                    status = serviceResultHeaderStatusUpdate
                    deptService = serviceResultRequest.deptService ?: requestUtils.getDepartmentId()
                    reportedBy = serviceResultRequest.reportedBy
                    reportedAt = LocalDateTime.now()
                    signedBy = serviceResultRequest.signedBy
                    signedAt = serviceResultRequest.signedAt
                    // Các trường khác nếu muốn update thì thêm vào đây
                }
            } else {
                // Không tồn tại → tạo mới
                ServiceResultHeader().apply {
                    serviceGroupId = serviceResultRequest?.serviceGroupId
                    code = serviceResultHeaderService.generateCode(serviceTypeCode)
                    this.registerServiceId = registerServiceId
                    registerOrderId = serviceResultRequest?.registerOrderId
                    registerOrderNumber = serviceResultRequest?.registerOrderNumber
                    conclusion = serviceResultRequest?.summaryResult
                    practiceMethod = null
                    description = serviceResultRequest?.description
                    instructions = serviceResultRequest?.instructions
                    status = serviceResultHeaderStatusUpdate
                    note = null
                    deptService = serviceResultRequest?.deptService ?: requestUtils.getDepartmentId()
                    reportedBy = serviceResultRequest?.reportedBy
                    reportedAt = LocalDateTime.now()
                    signedBy = serviceResultRequest?.signedBy
                    signedAt = serviceResultRequest?.signedAt
                }
            }

            serviceResultHeaderRepository.save(resultHeader)


            val resultDetailId: UUID? = when (serviceTypeCode) {
                ServiceTypeCode.FUNCTIONAL_TEST -> {
                    serviceResultFunctionTestService.createFunctionTest(
                        resultHeader.id,
                        registerServiceId,
                        serviceResultRequest,
                        attachFiles
                    )
                }

                ServiceTypeCode.DIAGNOSTIC_IMAGE -> {
                    serviceResultRadiologyService.createRadiology(
                        resultHeader.id,
                        registerServiceId,
                        serviceResultRequest,
                        attachFiles
                    )
                }

                else -> throw IllegalArgumentException("Mã loại dịch vụ không hỗ trợ: $serviceTypeCode")
            }
            // luu log thay doi trang thai
            serviceProcessService.create(registerServiceId, serviceResultRequest?.registerServiceStatus)

            val registerServiceStatusMapping = mapOf(
                ParaclinicalAction.SAVE_TEMPORARY to RegisterServiceStatus.EXECUTING,
                ParaclinicalAction.EXECUTED to RegisterServiceStatus.EXECUTING,
                ParaclinicalAction.SAVE to RegisterServiceStatus.PENDING_CONFIRMATION,
                ParaclinicalAction.CONFIRM to RegisterServiceStatus.PENDING_RESULT,
                ParaclinicalAction.RELEASE_RESULT to RegisterServiceStatus.RELEASE_RESULTS
            )
            val registerServiceStatusUpdate: RegisterServiceStatus? = registerServiceStatusMapping[action]

            val userService = serviceResultRequest?.signedBy
            val deptService = serviceResultRequest?.deptService ?: requestUtils.getDepartmentId()
            val isFilm = serviceResultRequest?.filmPrint ?: false
            outpatientClient.updateRegisterServiceWhenExecuteParaclinical(
                registerServiceId,
                registerServiceStatusUpdate,
                userService,
                deptService,
                isFilm
            )

            if (serviceResultRequest?.materialUsedPrescription != null) {
                clsMaterialsUsedService.createMaterialUsed(serviceResultRequest.materialUsedPrescription!!)
            }

            return ServiceResultRes(
                resultId = resultDetailId,
                resultStatus = registerServiceStatusUpdate
            )

        } catch (throwable: Throwable) {
            throw throwable
        }
    }

    @Transactional
    fun cancelExecutionOrCancelConfirm(
        registerServiceId: UUID,
        registerServiceStatus: RegisterServiceStatus
    ): ServiceResultHeader? {
        try {

            val serviceResultHeader = registerServiceId.let {
                serviceResultHeaderRepository.findByRegisterServiceIdAndIsDeletedAndIsActive(
                    it, false, true
                )
            }

            val newServiceResultHeaderStatus = when (registerServiceStatus) {
                RegisterServiceStatus.EXECUTING -> ClsServiceResultHeaderStatus.PENDING_EXECUTION
                RegisterServiceStatus.PENDING_RESULT -> ClsServiceResultHeaderStatus.PENDING_CONFIRMATION
                else -> serviceResultHeader?.status
            }
            serviceResultHeader?.status = newServiceResultHeaderStatus

            if (serviceResultHeader != null) {
                serviceResultHeaderRepository.save(serviceResultHeader)
            }
            // luu log thay doi trang thai
            serviceProcessService.create(registerServiceId, registerServiceStatus)

            outpatientClient.updateStatusRegisterServiceWhenCancelParaclinical(
                registerServiceId,
                registerServiceStatus,
            )

            return serviceResultHeader

        } catch (throwable: Throwable) {
            throw throwable
        }
    }

    fun getLinkImage(registerServiceId: UUID) {
//        pacsFeignClient.getLinkViewImage('risIp'.toString(), 'siteId', 1, 'thinhthon', 'signature', LocalDateTime.now())
    }
}