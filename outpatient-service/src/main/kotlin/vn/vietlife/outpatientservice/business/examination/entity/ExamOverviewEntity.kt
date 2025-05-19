package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "his_exam_overview")
data class ExamOverviewEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examId: Long? = null,
    var reasonId: Long? = null,
    var reasonOther: String? = null,
    var pathologicalProcess: String? = null,
    var compPhysicalExam: String? = null,
    var systemicExamination: String? = null,
    var preliminaryDiagnosis: String? = null,
) : BaseEntity() {
}