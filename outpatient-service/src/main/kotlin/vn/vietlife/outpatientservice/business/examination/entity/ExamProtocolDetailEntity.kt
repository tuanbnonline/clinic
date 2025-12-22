package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ProtocolConfigTypeEnumType
import vn.vietlife.core.constant.outpatient.ProtocolConfigType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(schema = "hms", name = "exam_protocol_detail")
data class ExamProtocolDetailEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var examId: UUID? = null,
    var protocolId: UUID? = null,
    var protocolConfigId: UUID? = null,
    @Type(ProtocolConfigTypeEnumType::class)
    @Column(columnDefinition = "hms.protocol_config_type")
    var type: ProtocolConfigType? = null,
    var data: Boolean? = null,
    var textNote: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()