package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.outpatientservice.business.examination.constants.ProtocolConfigType
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "his_exam_protocol_detail")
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
) : BaseEntity() {

}