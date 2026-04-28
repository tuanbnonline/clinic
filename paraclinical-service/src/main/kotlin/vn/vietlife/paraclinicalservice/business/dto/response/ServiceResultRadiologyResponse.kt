package vn.vietlife.paraclinicalservice.business.dto.response

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface ServiceResultRadiologyResponse {
    val registerServiceId: UUID?
    val serviceResultHeaderId: UUID?
    val serviceResultRadiologyId: UUID?
    val registerOrderNumber: String?
    val registerCode: String?
    val patientName: String?
    val gender: String?
    val dateOfBirth: LocalDate?
    val groupService: String?
    val serviceName: String?
    val signedAt: LocalDateTime?
    val signedBy: String?
    val emergency: Boolean?
}

data class ServiceResultRadiologyWithFiles(
    val information: ServiceResultRadiologyDetail,
    val attachments: List<AttachmentFeignResponse>? = null,
)

interface ServiceResultRadiologyDetail {
    val registerServiceId: UUID?
    val serviceResultHeaderId: UUID?
    val serviceResultRadiologyId: UUID?
    val registerOrderNumber: String?
    val registerCode: String?
    val patientName: String?
    val gender: String?
    val dateOfBirth: LocalDate?
    val groupService: String?
    val serviceName: String?
    val machineId: UUID?
    val studyDateTime: LocalDateTime?
    val reportTemplateId: UUID?
    val reportText: String?
    val reportedBy: UUID?
    val reportedAt: LocalDateTime?
    val signedAt: LocalDateTime?
    val signedBy: String?
    val description: String?
    val userOrder: String?
    val orderAt: String?
    val instructions: String?
    val icdContent: String?
    val filmPrint: Boolean?
    val registerServiceStatus: RegisterServiceStatus?
}