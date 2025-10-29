package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.core.constant.paraclinical.ClsServiceResultHeaderStatus
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultRequest
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultRes
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultHeaderRepository
import vn.vietlife.paraclinicalservice.constant.ServiceTypeCode
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.feign.OutpatientClient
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

    ) {

    @Transactional
    fun save(
        serviceTypeCode: String,
        registerServiceId: UUID,
        serviceResultRequest: ServiceResultRequest?,
        attachFiles: List<MultipartFile>?
    ): ServiceResultRes {
        try {
            val serviceResultHeaderStatus = when (serviceResultRequest?.registerServiceStatus) {
                RegisterServiceStatus.PENDING_EXECUTION -> ClsServiceResultHeaderStatus.PROCESSING
//                RegisterServiceStatus.EXECUTING -> ClsServiceResultHeaderStatus.PENDING_CONFIRMATION
//                RegisterServiceStatus.PENDING_CONFIRMATION -> ClsServiceResultHeaderStatus.PENDING_RESULT
//                RegisterServiceStatus.PENDING_RESULT -> ClsServiceResultHeaderStatus.COMPLETE
                else -> null
            }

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
                    status = serviceResultHeaderStatus
                    deptService = requestUtils.getDepartmentId()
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
                    status = serviceResultHeaderStatus
                    note = null
                    deptService = requestUtils.getDepartmentId()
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

                else -> throw IllegalArgumentException("Unsupported serviceTypeCode: $serviceTypeCode")
            }
            // luu log thay doi trang thai
            serviceProcessService.create(registerServiceId, serviceResultRequest?.registerServiceStatus)

            val registerServiceStatus = when (serviceResultRequest?.registerServiceStatus) {
                RegisterServiceStatus.PENDING_EXECUTION -> RegisterServiceStatus.EXECUTING
//                RegisterServiceStatus.EXECUTING -> RegisterServiceStatus.PENDING_CONFIRMATION
//                RegisterServiceStatus.PENDING_CONFIRMATION -> RegisterServiceStatus.PENDING_RESULT
//                RegisterServiceStatus.PENDING_RESULT -> RegisterServiceStatus.RELEASE_RESULTS
                else -> serviceResultRequest?.registerServiceStatus
            }
            val userService = serviceResultRequest?.signedBy
            val isFilm = serviceResultRequest?.isFilmPrint ?: false
            outpatientClient.updateStatusRegisterService(
                registerServiceId,
                registerServiceStatus,
                userService,
                isFilm
            )

            return ServiceResultRes(
                resultId = resultDetailId,
                resultStatus = registerServiceStatus
            )

        } catch (throwable: Throwable) {
            throw throwable
        }
    }
//    @Transactional
//    fun save(
//        serviceTypeCode: String,
//        registerServiceId: UUID,
//        serviceResultRequest: ServiceResultRequest?,
//        attachFiles: List<MultipartFile>?
//    ): ServiceResultHeader {
//        try {
//            val serviceResultHeader = ServiceResultHeader().apply {
//                serviceGroupId = serviceResultRequest?.serviceGroupId
//                code = serviceResultHeaderService.generateCode(serviceTypeCode)
//                this.registerServiceId = registerServiceId
//                registerOrderId = serviceResultRequest?.registerOrderId
//                registerOrderNumber = serviceResultRequest?.registerOrderNumber
//                conclusion = serviceResultRequest?.summaryResult
//                practiceMethod = null
//                description = serviceResultRequest?.description
//                instructions = serviceResultRequest?.instructions
//                status = ClsServiceResultHeaderStatus.CONFIRMED
//                note = null
//                deptService = requestUtils.getDepartmentId()
//                reportedBy = serviceResultRequest?.reportedBy
//                reportedAt = LocalDateTime.now()
//                signedBy = serviceResultRequest?.signedBy
//                signedAt = serviceResultRequest?.testDatetime
//            }
//            serviceResultHeaderRepository.save(serviceResultHeader)
//
//            when (serviceTypeCode) {
//                ServiceTypeCode.FUNCTIONAL_TEST -> {
//                    serviceResultFunctionTestService.createFunctionTest(
//                        serviceResultHeader.id,
//                        registerServiceId,
//                        serviceResultRequest,
//                        attachFiles
//                    )
//                }
//
//                ServiceTypeCode.DIAGNOSTIC_IMAGE -> {
//                    serviceResultRadiologyService.createRadiology(
//                        serviceResultHeader.id,
//                        registerServiceId,
//                        serviceResultRequest,
//                        attachFiles
//                    )
//                }
//            }
//            val registerServiceStatus = when (serviceResultRequest?.registerServiceStatus) {
//                RegisterServiceStatus.PENDING_EXECUTION -> RegisterServiceStatus.EXECUTING
//                RegisterServiceStatus.EXECUTING -> RegisterServiceStatus.PENDING_CONFIRMATION
//                RegisterServiceStatus.PENDING_CONFIRMATION -> RegisterServiceStatus.PENDING_RESULT
//                RegisterServiceStatus.PENDING_RESULT -> RegisterServiceStatus.RELEASE_RESULTS
//                else -> serviceResultRequest?.registerServiceStatus
//            }
//            val userService = serviceResultRequest?.signedBy
//            outpatientClient.updateStatusRegisterService(
//                registerServiceId,
//                registerServiceStatus,
//                userService
//            )
//
//            return serviceResultHeader
//
//        } catch (throwable: Throwable) {
//            throw throwable
//        }
//    }

    @Transactional
    fun cancelExecution(registerServiceId: UUID, registerServiceStatus: RegisterServiceStatus): ServiceResultHeader? {
        try {

            val serviceResultHeader = registerServiceId.let {
                serviceResultHeaderRepository.findByRegisterServiceIdAndIsDeletedAndIsActive(
                    it, false, true
                )
            }?.apply {
//                status = ClsServiceResultHeaderStatus.PENDING_EXECUTION
            }
            if (serviceResultHeader != null) {
                serviceResultHeaderRepository.save(serviceResultHeader)
            }

            // luu log thay doi trang thai
            serviceProcessService.create(registerServiceId, registerServiceStatus)

            outpatientClient.updateStatusRegisterService(
                registerServiceId,
                RegisterServiceStatus.PENDING_EXECUTION,
                null,
                false
            )

            return serviceResultHeader

        } catch (throwable: Throwable) {
            throw throwable
        }
    }
}