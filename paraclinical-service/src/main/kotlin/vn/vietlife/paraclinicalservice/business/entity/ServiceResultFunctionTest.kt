package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(schema = "hms", name = "service_result_function_test")
class ServiceResultFunctionTest(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var resultHeaderId: UUID? = null,
    var serviceDetailId: UUID? = null,
    var testType: UUID? = null,
    var machineId: UUID? = null,
    var testDatetime: LocalDateTime? = null,
    @Column(columnDefinition = "TEXT")
    var rawDataFile: String? = null,
    @Column(columnDefinition = "TEXT")
    var description: String? = null,
    @Column(columnDefinition = "TEXT")
    var summaryResult: String? = null,
    var templateId: UUID? = null,
)