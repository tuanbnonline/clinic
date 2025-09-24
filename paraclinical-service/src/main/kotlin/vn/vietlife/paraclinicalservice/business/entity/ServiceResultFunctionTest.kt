package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "service_result_function_test")
class ServiceResultFunctionTest(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var resultHeaderId: UUID? = null,
    var serviceDetailId: UUID? = null,
    var testType: UUID? = null,
    var machineId: UUID? = null,
    var testDatetime: LocalDateTime? = null,
    @Column(length = 2000)
    var rawDataFile: String? = null,
    @Column(length = 5000)
    var description: String? = null,
    @Column(length = 5000)
    var summaryResult: String? = null,
    var templateId: UUID? = null,
) {
}