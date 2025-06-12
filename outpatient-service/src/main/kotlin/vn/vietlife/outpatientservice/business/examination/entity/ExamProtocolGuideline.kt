package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "his_exam_protocol_guideline")
data class ExamProtocolGuideline(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var examId: Long? = null,
    var protocolId: Long? = null,
    var guidelineId: Long? = null,
    var employeeId: Long? = null,
    var note: String? = null,

    @Column(columnDefinition = "TEXT")
    var content: String? = null,
) : BaseEntity() {

}