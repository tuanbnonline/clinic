package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "his_exam_protocol")
data class ExamProtocol(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var siteId: Long? = null,
    var registerId: Long? = null,
    var patientId: Long? = null,
    var examId: Long? = null,
    var protocolId: Long? = null,
    var userId: Long? = null,
    var deptId: Long? = null,
) : BaseEntity() {

}