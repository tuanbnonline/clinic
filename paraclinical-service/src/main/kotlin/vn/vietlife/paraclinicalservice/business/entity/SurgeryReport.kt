package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.SurgeryReportStatusEnumType
import vn.vietlife.core.constant.paraclinical.SurgeryReportStatus
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@ResourceDef(code = "SURGERY_REPORT", name = "Báo cáo phẫu thuật")
@Entity
@Table(schema = "hms", name = "surgery_report")
class SurgeryReport(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var reportCode: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceResultProcedureId: UUID? = null,
    var surgeryDate: LocalDate? = null,
    var surgeryType: UUID? = null,
    var diagnosisBefore: String? = null,
    var diagnosisAfter: String? = null,
    var indicationReason: String? = null,
    var surgicalMethod: UUID? = null,
    var startTime: LocalDateTime? = null,
    var endTime: LocalDateTime? = null,
    var anesthesiaMethod: UUID? = null,
    var complication: String? = null,
    @Column(columnDefinition = "TEXT")
    var surgeryBrief: String? = null,
    @Column(columnDefinition = "TEXT")
    var resultSummary: String? = null,
    @Column(columnDefinition = "TEXT")
    var recommendation: String? = null,
    @Type(SurgeryReportStatusEnumType::class)
    @Column(columnDefinition = "hms.surgery_report_status")
    var status: SurgeryReportStatus? = null,
    var signedAt: LocalDateTime? = null,
    var signedBy: UUID? = null,
) : BaseEntity()