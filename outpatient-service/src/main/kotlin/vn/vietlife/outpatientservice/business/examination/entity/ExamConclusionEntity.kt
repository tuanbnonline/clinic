package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@Entity
@Table(name = "exam_conclusion")
data class ExamConclusionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var definitiveDiagnosis: String? = null,
    var treatmentConsultation: String? = null,
    var treatmentConclusion: String? = null,
    var appointment: Boolean? = null,
    var appointmentDate: LocalDate? = null,
    var treatmentPlan: UUID? = null,
    var inpDept: UUID? = null,
    var hospitalId: UUID? = null,
    var transferSiteId: UUID? = null,
    var facilityId: UUID? = null,
    var collaboratingDoctorId: UUID? = null,
) : BaseEntity() {
}