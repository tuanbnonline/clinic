package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "his_exam_protocol_guideline")
data class ExamProtocolGuideline(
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
) : BaseEntity() {

}