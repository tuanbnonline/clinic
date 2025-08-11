package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "his_exam_protocol")
data class ExamProtocol(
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
) : BaseEntity() {

}