package vn.vietlife.customerservice.business.serviceCustomerCombo.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*


@Entity
@Table(schema = "hms", name = "service_combo_customer_history")
class ServiceComboCustomerHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var serviceComboCustomerId: UUID? = null,
    var serviceId: UUID? = null,
    var quantity: Int? = null,
//    var quantityUsed: Int? = null,
//    var quantityLeft: Int? = null,
    var date: LocalDateTime? = null,
    var registerId: UUID? = null,
    var siteId: UUID? = null,
) : BaseEntity()