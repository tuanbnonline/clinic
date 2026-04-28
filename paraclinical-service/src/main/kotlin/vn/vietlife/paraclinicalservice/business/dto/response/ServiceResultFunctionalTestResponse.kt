package vn.vietlife.paraclinicalservice.business.dto.response

import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface ServiceResultFunctionalTestResponse {
    val registerServiceId: UUID?
    val serviceResultHeaderId: UUID?
    val serviceResultFunctionTestId: UUID?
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

interface ServiceResultFunctionalTestDetail {
    val registerServiceId: UUID?
    val serviceResultHeaderId: UUID?
    val serviceResultFunctionTestId: UUID?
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
    val registerServiceStatus: RegisterServiceStatus?
}

data class ServiceResultFunctionalTestWithFiles(
    val information: ServiceResultFunctionalTestDetail,
    val attachments: List<AttachmentFeignResponse>? = null,
)