package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate

@Entity
@Table(name = "his_exam_conclusion")
data class ExamConclusionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examId: Long? = null,
    var definitiveDiagnosis: String? = null,
    var treatmentConsultation: String? = null,
    var treatmentConclusion: String? = null,
    var appointment: Boolean? = null,
    var appointmentDate: LocalDate? = null,
    var treatmentPlan: Long? = null,
    var inpDept: Long? = null,
    var hospitalId: Long? = null,
) : BaseEntity() {
}