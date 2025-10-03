package vn.vietlife.paraclinicalservice.business.service

import org.apache.commons.lang3.StringUtils
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.file.ObjectType
import vn.vietlife.paraclinicalservice.business.dto.ServiceResultRequest
import vn.vietlife.paraclinicalservice.business.dto.request.ServiceResultRadiologyRequest
import vn.vietlife.paraclinicalservice.business.dto.response.ServiceResultRadiologyDetail
import vn.vietlife.paraclinicalservice.business.dto.response.ServiceResultRadiologyResponse
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultRadiology
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultRadiologyRepository
import vn.vietlife.utils.feign.FileClient
import java.util.*

@Service
class ServiceResultRadiologyService(
    private val serviceResultRadiologyRepo: ServiceResultRadiologyRepository,
    val fileClient: FileClient,
) {
    val logger = LoggerFactory.getLogger(this::class.java)

    fun getAllCompleted(
        serviceTypeCode: String?,
        request: ServiceResultRadiologyRequest, pageable: Pageable
    ): Page<ServiceResultRadiologyResponse> {
        if (StringUtils.isBlank(request.registerCode)) {
            request.registerCode = null
        }
        if (StringUtils.isBlank(request.registerOrderNumber)) {
            request.registerOrderNumber = null
        }
        if (StringUtils.isBlank(request.patientName)) {
            request.patientName = null
        }
        return serviceResultRadiologyRepo.findAllCompleted(serviceTypeCode, request, pageable)
    }

    fun getDetail(serviceResultRadiologyId: UUID?): ServiceResultRadiologyDetail {
        return serviceResultRadiologyRepo.getDetail(serviceResultRadiologyId)
    }

    fun createRadiology(
        serviceResultHeaderId: UUID?,
        registerServiceId: UUID,
        serviceResultRequest: ServiceResultRequest?,
        attachFiles: List<MultipartFile>?
    ): ServiceResultRadiology {
        try {
            val serviceResultRadiology = ServiceResultRadiology().apply {
                resultHeaderId = serviceResultHeaderId
                this.registerServiceId = registerServiceId
                accessionNo = null
                studyDatetime = serviceResultRequest?.testDatetime
                modality = null
                machineId = serviceResultRequest?.machineId
                imageCount = serviceResultRequest?.imageCount
                reportText = serviceResultRequest?.summaryResult
                reportTemplateId = serviceResultRequest?.templateId
                pacsStudyUid = serviceResultRequest?.pacsStudyUid
                pacsSeriesInfo = serviceResultRequest?.pacsSeriesInfo.toString()
                note = null
            }
            serviceResultRadiologyRepo.save(serviceResultRadiology)

            if (attachFiles != null && attachFiles.isNotEmpty()) {
                fileClient.uploadLocalMultipleFiles(
                    attachFiles,
                    serviceResultRadiology.id!!,
                    ObjectType.SERVICE_RESULT_RADIOLOGY
                )
            }
            return serviceResultRadiology
        } catch (e: Exception) {
            logger.error("Error create: radiology", e)
            throw e
        }
    }
}