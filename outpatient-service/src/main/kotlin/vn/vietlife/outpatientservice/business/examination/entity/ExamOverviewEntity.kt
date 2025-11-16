package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.SoftDeletableEntity
import java.util.*

@Entity
@Table(name = "exam_overview")
data class ExamOverviewEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var reasonOther: String? = null,

//    var pathologicalProcess: String? = null,
    @Column(length = 200)
    var pastMedicalHistory: String? = null,
    @Column(length = 200)
    var presentIllnessHistory: String? = null,
    @Column(length = 500)
    var compPhysicalExam: String? = null,
    @Column(length = 200)
    var systemicExamination: String? = null,
    @Column(length = 500)
    var preliminaryDiagnosis: String? = null,
) : SoftDeletableEntity()