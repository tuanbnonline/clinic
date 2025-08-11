package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(name = "his_exam_overview")
data class ExamOverviewEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var reasonOther: String? = null,
    var pathologicalProcess: String? = null,
    var compPhysicalExam: String? = null,
    var systemicExamination: String? = null,
    var preliminaryDiagnosis: String? = null,
) : SoftDeletableEntity() {
}