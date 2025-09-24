package vn.vietlife.paraclinicalservice.business.dto.response

import vn.vietlife.core.constant.paraclinical.SurgeryReportStatus
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class SurgeryReportResponseWithFiles(
    val information: SurgeryReportResponse? = null,
    val attachments: List<AttachmentFeignResponse>? = null,
)


interface SurgeryReportResponse {
    fun getId(): UUID?
    fun getReportCode(): String?
    fun getPatientId(): UUID?
    fun getRegisterId(): UUID?
    fun getServiceDetailId(): UUID?
    fun getServiceResultProcId(): UUID?
    fun getSurgeryDate(): LocalDate?
    fun getSurgeryType(): Long?
    fun getServiceId(): UUID?
    fun getServiceCode(): String?
    fun getDiagnosisBefore(): String?
    fun getDiagnosisAfter(): String?
    fun getIndicationReason(): String?
    fun getSurgicalMethod(): UUID?
    fun getStartTime(): LocalDateTime?
    fun getEndTime(): LocalDateTime?
    fun getAnesthesiaMethod(): UUID?
    fun getComplication(): String?
    fun getSurgeryBrief(): String?
    fun getResultSummary(): String?
    fun getRecommendation(): String?
    fun getStatus(): SurgeryReportStatus?
    fun getSignedAt(): LocalDateTime?
    fun getSignedBy(): UUID?
}

