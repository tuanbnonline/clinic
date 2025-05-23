package vn.vietlife.outpatientservice.business.examination.dto.response

import vn.vietlife.outpatientservice.business.examination.entity.ExamConclusionEntity
import java.time.LocalDate

data class ExamConclusionResponse(
    var id: Long? = null,
    var definitiveDiagnosis: String? = null,
    var treatmentConsultation: String? = null,
    var treatmentConclusion: String? = null,
    var appointment: Boolean? = null,
    var appointmentDate: LocalDate? = null,
    var treatmentPlan: Long? = null,
    var inpDept: Long? = null,
    var hospitalId: Long? = null,
    var icds: List<ExamIcdDTO>?,
) {
    constructor(examConclusion: ExamConclusionEntity, icds: List<ExamIcdDTO>?) : this(
        id = examConclusion.id,
        definitiveDiagnosis = examConclusion.definitiveDiagnosis,
        treatmentConsultation = examConclusion.treatmentConsultation,
        treatmentConclusion = examConclusion.treatmentConclusion,
        appointment = examConclusion.appointment,
        appointmentDate = examConclusion.appointmentDate,
        treatmentPlan = examConclusion.treatmentPlan,
        inpDept = examConclusion.inpDept,
        hospitalId = examConclusion.hospitalId,
        icds
    )
}

