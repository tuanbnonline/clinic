package vn.vietlife.paraclinicalservice.business.service

import org.apache.commons.lang3.StringUtils
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultRequest
import vn.vietlife.paraclinicalservice.business.dto.request.ServiceResultFunctionalTestRequest
import vn.vietlife.paraclinicalservice.business.dto.response.ServiceResultFunctionalTestResponse
import vn.vietlife.paraclinicalservice.business.dto.response.ServiceResultFunctionalTestWithFiles
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultFunctionTest
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultFunctionTestRepository
import vn.vietlife.utils.feign.FileClient
import java.time.LocalDateTime
import java.util.*

@Service
class ServiceResultFunctionTestService(
    val serviceResultFunctionTestRepository: ServiceResultFunctionTestRepository,
    val fileClient: FileClient,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun getAllCompleted(
        serviceTypeCode: String?,
        request: ServiceResultFunctionalTestRequest, pageable: Pageable
    ): Page<ServiceResultFunctionalTestResponse> {
        if (StringUtils.isBlank(request.registerCode)) {
            request.registerCode = null
        }
        if (StringUtils.isBlank(request.registerOrderNumber)) {
            request.registerOrderNumber = null
        }
        if (StringUtils.isBlank(request.patientName)) {
            request.patientName = null
        }
        return serviceResultFunctionTestRepository.findAllCompleted(serviceTypeCode, request, pageable)
    }

    @Transactional
    fun createFunctionTest(
        serviceResultHeaderId: UUID?,
        registerServiceId: UUID,
        serviceResultRequest: ServiceResultRequest?,
        attachFiles: List<MultipartFile>?
    ): UUID? {
        try {
//            val serviceResultFunctionTest = ServiceResultFunctionTest().apply {
//                resultHeaderId = serviceResultHeaderId
//                serviceDetailId = registerServiceId
//                testType = null
//                machineId = serviceResultRequest?.machineId
//                testDatetime = serviceResultRequest?.testDatetime
//                rawDataFile = null
//                description = serviceResultRequest?.description
//                summaryResult = serviceResultRequest?.summaryResult
//                templateId = serviceResultRequest?.reportTemplateId
//            }
//
//            serviceResultFunctionTestRepository.save(serviceResultFunctionTest)

            val serviceResultFunctionTest = serviceResultRequest?.registerServiceId?.let {
                serviceResultFunctionTestRepository.findByServiceDetailIdAndResultHeaderId(
                    it, serviceResultHeaderId
                )
            }

            val functionTest = if (serviceResultFunctionTest != null) {
                serviceResultFunctionTest.apply {
                    testType = null
                    machineId = serviceResultRequest.machineId
                    testDatetime = serviceResultRequest.testDatetime
                    rawDataFile = null
                    description = serviceResultRequest.description
                    summaryResult = serviceResultRequest.summaryResult
                    templateId = serviceResultRequest.reportTemplateId
                }
            } else {
                // Không tồn tại → tạo mới
                ServiceResultFunctionTest().apply {
                    resultHeaderId = serviceResultHeaderId
                    serviceDetailId = registerServiceId
                    testType = null
                    machineId = serviceResultRequest?.machineId
                    testDatetime = serviceResultRequest?.testDatetime
                    rawDataFile = null
                    description = serviceResultRequest?.description
                    summaryResult = serviceResultRequest?.summaryResult
                    templateId = serviceResultRequest?.reportTemplateId
                }
            }

            serviceResultFunctionTestRepository.save(functionTest)

//            if (attachFiles != null && attachFiles.isNotEmpty()) {
//                fileClient.uploadLocalMultipleFiles(
//                    attachFiles,
//                    serviceResultFunctionTest.id!!,
//                    ObjectType.SERVICE_RESULT_FUNCTION_TEST
//                )
//            }

            fileClient.deleteByObjectIdAndObjectType(
                objectId = functionTest.id!!,
                objectType = ObjectType.SERVICE_RESULT_FUNCTION_TEST
            )

            attachFiles?.let {
                fileClient.uploadLocalMultipleFiles(
                    files = it,
                    objectId = functionTest.id!!,
                    objectType = ObjectType.SERVICE_RESULT_FUNCTION_TEST
                )
            }

            return functionTest.id
        } catch (e: Exception) {
            logger.error("Error create: function-test", e)
            throw e
        }
    }
//    @Transactional
//    fun createFunctionTest(
//        serviceResultHeaderId: UUID?,
//        registerServiceId: UUID,
//        serviceResultRequest: ServiceResultRequest?,
//        attachFiles: List<MultipartFile>?
//    ): ServiceResultFunctionTest {
//        try {
//            val serviceResultFunctionTest = ServiceResultFunctionTest().apply {
//                resultHeaderId = serviceResultHeaderId
//                serviceDetailId = registerServiceId
//                testType = null
//                machineId = serviceResultRequest?.machineId
//                testDatetime = serviceResultRequest?.testDatetime
//                rawDataFile = null
//                description = serviceResultRequest?.description
//                summaryResult = serviceResultRequest?.summaryResult
//                templateId = serviceResultRequest?.reportTemplateId
//            }
//
//            serviceResultFunctionTestRepository.save(serviceResultFunctionTest)
//
////            if (attachFiles != null && attachFiles.isNotEmpty()) {
////                fileClient.uploadLocalMultipleFiles(
////                    attachFiles,
////                    serviceResultFunctionTest.id!!,
////                    ObjectType.SERVICE_RESULT_FUNCTION_TEST
////                )
////            }
//
//            attachFiles?.let {
//                fileClient.uploadLocalMultipleFiles(
//                    files = it,
//                    objectId = serviceResultFunctionTest.id!!,
//                    objectType = ObjectType.SERVICE_RESULT_FUNCTION_TEST
//                )
//            }
//
//            return serviceResultFunctionTest
//        } catch (e: Exception) {
//            logger.error("Error create: function-test", e)
//            throw e
//        }
//    }

    fun getDetail(serviceResultFunctionTestId: UUID?): ServiceResultFunctionalTestWithFiles {
        val information = serviceResultFunctionTestRepository.getDetail(serviceResultFunctionTestId)
        val attachments =
            information.serviceResultFunctionTestId?.let {
                fileClient.getByObjectIdAndObjectType(it, ObjectType.SERVICE_RESULT_FUNCTION_TEST).run {
                    if (status == HttpStatus.OK.value()) data else emptyList()
                }
            }
        return ServiceResultFunctionalTestWithFiles(
            information = information,
            attachments = attachments,
        )
    }
}