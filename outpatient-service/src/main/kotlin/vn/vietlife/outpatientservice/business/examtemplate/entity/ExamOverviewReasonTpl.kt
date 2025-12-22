package vn.vietlife.outpatientservice.business.examtemplate.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_overview_reason_tpl")
class ExamOverviewReasonTpl(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examOverviewTemplateId: UUID? = null,
    var reasonId: UUID? = null,
) : BaseEntity()