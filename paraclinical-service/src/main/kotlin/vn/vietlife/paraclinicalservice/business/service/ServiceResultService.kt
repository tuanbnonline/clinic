package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultRequest
import vn.vietlife.paraclinicalservice.business.entity.ClsServiceResultHeaderStatus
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

    ) {

    @Transactional
    fun save(
        serviceTypeCode: String,
        registerServiceId: UUID,
        serviceResultRequest: ServiceResultRequest?,
        attachFiles: List<MultipartFile>?
    ): ServiceResultHeader {
        try {
            val serviceResultHeader = ServiceResultHeader().apply {
                serviceGroupId = serviceResultRequest?.serviceGroupId
                code = serviceResultHeaderService.generateCode(serviceTypeCode)
                this.registerServiceId = registerServiceId
                registerOrderId = serviceResultRequest?.registerOrderId
                registerOrderNumber = serviceResultRequest?.registerOrderNumber
                conclusion = serviceResultRequest?.summaryResult
                practiceMethod = null
                description = serviceResultRequest?.description
                status = ClsServiceResultHeaderStatus.CONFIRMED
                note = null
                deptService = requestUtils.getDepartmentId()
                reportedBy = serviceResultRequest?.reportedBy
                reportedAt = LocalDateTime.now()
                signedBy = serviceResultRequest?.signedBy
                signedAt = serviceResultRequest?.testDatetime
            }
            serviceResultHeaderRepository.save(serviceResultHeader)

            when (serviceTypeCode) {
                ServiceTypeCode.FUNCTIONAL_TEST -> {
                    serviceResultFunctionTestService.createFunctionTest(
                        serviceResultHeader.id,
                        registerServiceId,
                        serviceResultRequest,
                        attachFiles
                    )
                }

                ServiceTypeCode.DIAGNOSTIC_IMAGE -> {
                    serviceResultRadiologyService.createRadiology(
                        serviceResultHeader.id,
                        registerServiceId,
                        serviceResultRequest,
                        attachFiles
                    )
                }
            }
            val registerServiceStatus = RegisterServiceStatus.EXECUTED
            val userService = serviceResultRequest?.signedBy
            outpatientClient.updateStatusRegisterService(
                registerServiceId,
                registerServiceStatus,
                userService
            )

            return serviceResultHeader

        } catch (throwable: Throwable) {
            throw throwable
        }
    }
}