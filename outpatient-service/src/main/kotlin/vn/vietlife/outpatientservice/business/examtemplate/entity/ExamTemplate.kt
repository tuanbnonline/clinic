package vn.vietlife.outpatientservice.business.examtemplate.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "EXAM_TEMPLATE", name = "Kết quả mẫu phiếu khám")
@Entity
@Table(schema = "hms", name = "exam_template")
class ExamTemplate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var serviceId: UUID? = null,
    var protocolId: UUID? = null,
    var owner: UUID? = null,
    var isPublic: Boolean? = true,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()