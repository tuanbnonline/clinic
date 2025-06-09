package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import vn.vietlife.outpatientservice.business.register.constants.ExaminationDocType
import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime

@Entity
@Table(name = "his_exam")
data class ExamEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var siteId: Long? = null,
    var registerId: Long? = null,
    var patientId: Long? = null,
    var serviceId: Long? = null,
    var deptId: Long? = null,
    var doctorId: Long? = null,
    var protocolId: Long? = null,
    var examNumber: String? = null,
    var examDocType: ExaminationDocType? = null,
    var examDate: LocalDate? = null,
    var examTime: LocalDateTime? = null,
    var examStatus: ExaminationStatus? = null,
    var finishedAt: LocalDateTime? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}