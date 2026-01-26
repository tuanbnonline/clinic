package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.examtemplate.dto.response.ExamTemplateGeneralResponse
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_overview")
data class ExamOverviewEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var reasonOther: String? = null,

//    var pathologicalProcess: String? = null,
    @Column(length = 500)
    var pastMedicalHistory: String? = null,
    @Column(length = 500)
    var presentIllnessHistory: String? = null,
    @Column(length = 1000)
    var compPhysicalExam: String? = null,
    @Column(length = 500)
    var systemicExamination: String? = null,
    @Column(length = 1000)
    var preliminaryDiagnosis: String? = null,
) : SoftDeletableEntity() {
    constructor(examId: UUID, general: ExamTemplateGeneralResponse) : this(
        examId = examId,
        reasonOther = general.reasonOther,
        pastMedicalHistory = general.pastMedicalHistory,
        presentIllnessHistory = general.presentIllnessHistory,
        compPhysicalExam = general.compPhysicalExam,
        systemicExamination = general.systemicExamination,
        preliminaryDiagnosis = general.preliminaryDiagnosis,
    )
}