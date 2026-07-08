package vn.vietlife.paymentservice.business.payment.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.time.LocalDateTime
import java.util.*


// P3: dat ten JPA entity rieng - customer module cung map bang nay (entity name phai duy nhat)
@Entity(name = "PaymentServiceComboCustomerHistory")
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
    var isActive: Boolean? = null,
    var isDeleted: Boolean? = null,
) : BaseEntity()