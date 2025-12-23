package vn.vietlife.paraclinicalservice.business.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "hms", name = "service_result_proc_user")
class ServiceResultProcUser(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var serviceOrderId: UUID? = null,
    var serviceDetailId: UUID? = null,
    var serviceResultProcId: UUID? = null,
    var roleId: UUID? = null,
    var employeeId: UUID? = null,
)