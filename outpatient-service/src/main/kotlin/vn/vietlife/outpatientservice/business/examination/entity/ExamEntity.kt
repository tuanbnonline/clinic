package vn.vietlife.outpatientservice.business.examination.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ExaminationDocTypeEnumType
import vn.vietlife.core.config.enum.ExaminationStatusEnumType
import vn.vietlife.core.constant.outpatient.ExaminationDocType
import vn.vietlife.core.constant.outpatient.ExaminationStatus
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "EXAMINATION", name = "Phiếu khám")
@Entity
@Table(schema = "hms", name = "exam")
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
    @Type(ExaminationDocTypeEnumType::class)
    @Column(columnDefinition = "hms.examination_doc_type")
    var examDocType: ExaminationDocType? = null,
    var examDate: LocalDate? = null,
    var examTime: LocalDateTime? = null,
    @Type(ExaminationStatusEnumType::class)
    @Column(columnDefinition = "hms.examination_status")
    var examStatus: ExaminationStatus? = null,
    var finishedAt: LocalDateTime? = null,
    var hasSurvey: Boolean? = false,
    var cancelReason: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()