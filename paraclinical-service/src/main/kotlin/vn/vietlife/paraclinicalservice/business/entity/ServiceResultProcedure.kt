package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "hms", name = "service_result_procedure")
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
    @Column(columnDefinition = "TEXT")
    var summary: String? = null,
    @Column(columnDefinition = "TEXT")
    var resultConclusion: String? = null,
) : BaseEntity()