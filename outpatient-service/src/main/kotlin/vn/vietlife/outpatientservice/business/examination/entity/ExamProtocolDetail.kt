package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.examination.constants.ProtocolConfigType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "exam_protocol_detail")
data class ExamProtocolDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var protocolId: UUID? = null,
    var protocolConfigId: UUID? = null,
    var type: ProtocolConfigType? = null,
    var data: Boolean? = null,
    var textNote: String? = null,
) : BaseEntity()