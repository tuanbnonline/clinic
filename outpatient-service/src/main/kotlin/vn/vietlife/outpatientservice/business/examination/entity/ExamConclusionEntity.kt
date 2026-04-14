package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.TreatmentPlanEnumType
import vn.vietlife.core.constant.outpatient.TreatmentPlan
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_conclusion")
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
    @Type(TreatmentPlanEnumType::class)
    @Column(columnDefinition = "hms.treatment_plan")
    var treatmentPlan: TreatmentPlan? = null,
    var inpDept: UUID? = null,
    var hospitalId: UUID? = null,
    var transferSiteId: UUID? = null,
    var facilityId: UUID? = null,
    var collaboratingDoctorId: UUID? = null,
    var surgery: Boolean? = false,
    var surgeryServiceId: UUID? = null,
    var surgeryDate: LocalDate? = null,
    var surgeryFacilityId: UUID? = null,
    var outpatientFromDate: LocalDate? = null,
    var outpatientToDate: LocalDate? = null,
    var note: String? = null,
) : BaseEntity() {
}