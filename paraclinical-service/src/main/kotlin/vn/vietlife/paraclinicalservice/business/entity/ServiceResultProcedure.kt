package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "service_result_procedure")
class ServiceResultProcedure(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var resultHeaderId: UUID? = null,
    var serviceDetailId: UUID? = null,
    var patientId: UUID? = null,
    var procedureDatetime: LocalDate? = null,
    var startTime: LocalDateTime? = null,
    var endTime: LocalDateTime? = null,
    var anesthesiaType: UUID? = null,
    var practiceMethod: UUID? = null,
    var summary: String? = null,
    var resultConclusion: String? = null,
    var reportFile: String? = null,
) : BaseEntity() {
}