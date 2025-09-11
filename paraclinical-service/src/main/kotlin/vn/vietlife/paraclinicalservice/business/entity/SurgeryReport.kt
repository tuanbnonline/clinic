package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "surgery_report")
class SurgeryReport(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var reportCode: String? = null,
    var patientId: UUID? = null,
    var registerId: UUID? = null,
    var serviceDetailId: UUID? = null,
    var serviceResultProcId: UUID? = null,
    var surgeryDate: LocalDate? = null,
    var surgeryType: Long? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var diagnosisBefore: String? = null,
    var diagnosisAfter: String? = null,
    var indicationReason: String? = null,
    var surgicalMethod: Long? = null,
    var startTime: LocalDateTime? = null,
    var endTime: LocalDateTime? = null,
    var anesthesiaMethod: Long? = null,
    var complication: String? = null,
    var resultSummary: String? = null,
    var recommendation: String? = null,
    var signedAt: LocalDateTime? = null,
    var signedBy: UUID? = null,
) {
}