package vn.vietlife.paraclinicalservice.business.dto.request

import jakarta.validation.constraints.NotNull
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.core.constant.paraclinical.SurgeryReportStatus
import vn.vietlife.paraclinicalservice.business.entity.SurgeryReport
import java.util.*

data class SurgeryReportRequest(
    @field:NotNull
    var registerServiceId: UUID,

    var diagnosisBefore: String? = null,
    var diagnosisAfter: String? = null,
    var indicationReason: String? = null,
    var complication: String? = null,
    var surgeryBrief: String? = null,

    var attachments: MutableList<MultipartFile>? = null,
    var deleteAttachmentIds: MutableList<UUID>? = null,
    var resultSummary: String? = null,
    var recommendation: String? = null,
    var signedBy: UUID? = null,

    var status: SurgeryReportStatus? = null,

//    var registerId: UUID? = null,
//    var serviceDetailId: UUID? = null,
//    var serviceResultProcId: UUID? = null,
//    var surgeryDate: LocalDate? = null,
//    var surgeryType: Long? = null,
//    var serviceId: UUID? = null,
//    var serviceCode: String? = null,
//
//    var surgicalMethod: Long? = null,
//    var startTime: LocalDateTime? = null,
//    var endTime: LocalDateTime? = null,
//    var anesthesiaMethod: Long? = null,
//    var status: SurgeryReportStatus? = null,
//    var signedAt: LocalDateTime? = null,
) {
    fun toSurgeryReport(): SurgeryReport {
        return SurgeryReport(
            diagnosisBefore = this.diagnosisBefore,
            diagnosisAfter = this.diagnosisAfter,
            indicationReason = this.indicationReason,
            complication = this.complication,
            surgeryBrief = this.surgeryBrief,
            resultSummary = this.resultSummary,
            recommendation = this.recommendation,
        )
    }
}
