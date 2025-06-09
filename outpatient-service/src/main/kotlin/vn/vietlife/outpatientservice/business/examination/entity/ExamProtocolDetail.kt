package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.examination.constants.ProtocolConfigType
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "his_exam_protocol_detail")
data class ExamProtocolDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examId: Long? = null,
    var protocolId: Long? = null,
    var protocolConfigId: Long? = null,
    var type: ProtocolConfigType? = null,
    var data: Boolean? = null,
    var textNote: String? = null,
) : BaseEntity() {

}