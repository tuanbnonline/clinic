package vn.vietlife.outpatientservice.business.examtemplate.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "exam_overview_template")
class ExamOverviewTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examTemplateId: UUID? = null,
    @Column(length = 2000)
    var reasonOther: String? = null,
//    @Column(length = 2000)
//    var pathologicalProcess: String? = null,
    @Column(length = 2000)
    var pastMedicalHistory: String? = null,
    @Column(length = 2000)
    var presentIllnessHistory: String? = null,
    @Column(length = 2000)
    var compPhysicalExam: String? = null,
    @Column(length = 2000)
    var systemicExamination: String? = null,
    @Column(length = 2000)
    var preliminaryDiagnosis: String? = null,
    @Column(length = 2000)
    var note: String? = null,
) : BaseEntity()