package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_protocol")
data class ExamProtocolEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var registerId: UUID? = null,
    var patientId: UUID? = null,
    var examId: UUID? = null,
    var protocolId: UUID? = null,
    var userId: UUID? = null,
    var deptId: UUID? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()