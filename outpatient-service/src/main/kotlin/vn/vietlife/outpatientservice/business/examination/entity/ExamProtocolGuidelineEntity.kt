package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_protocol_guideline")
data class ExamProtocolGuidelineEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var protocolId: UUID? = null,
    var guidelineId: UUID? = null,
    var employeeId: UUID? = null,
    var note: String? = null,

    @Column(columnDefinition = "TEXT")
    var content: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()