package vn.vietlife.customerservice.business.serviceCustomerCombo.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*


@Entity
@Table(schema = "hms", name = "service_combo_customer_detail")
class ServiceComboCustomerDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var serviceComboCustomerId: UUID? = null,
//    var comboId: UUID? = null,
//    var customerId: UUID? = null,
    var serviceId: UUID? = null,
    var quantity: Int? = null,
    var quantityUsed: Int? = null,
    var quantityLeft: Int? = null,
) : BaseEntity()