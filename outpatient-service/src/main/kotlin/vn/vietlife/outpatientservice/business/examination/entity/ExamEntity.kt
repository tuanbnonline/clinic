package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.outpatientservice.business.register.constants.ExaminationDocType
import vn.vietlife.outpatientservice.business.register.constants.ExaminationStatus
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "exam")
data class ExamEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var registerId: UUID? = null,
    var patientId: UUID? = null,
    var serviceId: UUID? = null,
    var deptId: UUID? = null,
    var doctorId: UUID? = null,
    var protocolId: UUID? = null,
    var examNumber: String? = null,
    var examDocType: ExaminationDocType? = null,
    var examDate: LocalDate? = null,
    var examTime: LocalDateTime? = null,
    var examStatus: ExaminationStatus? = null,
    var finishedAt: LocalDateTime? = null,
    var hasSurvey: Boolean? = false,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}