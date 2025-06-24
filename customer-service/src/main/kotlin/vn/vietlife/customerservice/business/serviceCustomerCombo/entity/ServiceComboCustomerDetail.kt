package vn.vietlife.customerservice.business.serviceCustomerCombo.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity


@Entity
@Table(name = "service_combo_customer_detail")
class ServiceComboCustomerDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var serviceComboCustomerId: Long? = null,
//    var comboId: Long? = null,
//    var customerId: Long? = null,
    var serviceId: Long? = null,
    var quantity: Int? = null,
    var quantityUsed: Int? = null,
    var quantityLeft: Int? = null,
) : BaseEntity() {
}