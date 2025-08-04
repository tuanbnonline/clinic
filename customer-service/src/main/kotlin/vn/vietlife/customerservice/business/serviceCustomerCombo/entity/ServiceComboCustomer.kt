package vn.vietlife.customerservice.business.serviceCustomerCombo.entity

import jakarta.persistence.*
import vn.vietlife.customerservice.constant.PaymentStatus
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "service_combo_customer")
class ServiceComboCustomer(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,
    var siteId: Long? = null,
    var comboId: Long? = null,
    var customerId: Long? = null,
    var contractNumber: String? = null,
    var contractTime: LocalDateTime? = null,
    var activeTime: LocalDateTime? = null,
    var expireTime: LocalDateTime? = null,
    var priceBase: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var employeeId: Long? = null,
    var paymentStatus: PaymentStatus? = PaymentStatus.UNPAID,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()