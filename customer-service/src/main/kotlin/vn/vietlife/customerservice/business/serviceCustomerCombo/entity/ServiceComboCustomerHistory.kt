package vn.vietlife.customerservice.business.serviceCustomerCombo.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime


@Entity
@Table(name = "service_combo_customer_history")
class ServiceComboCustomerHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var serviceComboCustomerId: Long? = null,
    var serviceId: Long? = null,
    var quantity: Int? = null,
//    var quantityUsed: Int? = null,
//    var quantityLeft: Int? = null,
    var date: LocalDateTime? = null,
    var registerId: Long? = null,
    var siteId: Long? = null
) : BaseEntity() {
}