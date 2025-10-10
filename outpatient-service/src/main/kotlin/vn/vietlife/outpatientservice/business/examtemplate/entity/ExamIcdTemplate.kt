package vn.vietlife.outpatientservice.business.examtemplate.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.examination.constants.ExamIcdType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "exam_icd_template")
class ExamIcdTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examOverviewTemplateId: UUID? = null,
    var type: ExamIcdType? = null,
    var isPrimary: Boolean? = null,
    var icdId: UUID? = null,
    var icdCode: String? = null,
    var icdContent: String? = null,
) : BaseEntity()