package vn.vietlife.customerservice.business.serviceCustomerCombo.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.customerservice.constant.PaymentStatus
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

@Entity
@Table(name = "service_combo_customer")
class ServiceComboCustomer(
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var comboId: UUID? = null,
    var customerId: UUID? = null,
    var contractNumber: String? = null,
    var contractTime: LocalDateTime? = null,
    var activeTime: LocalDateTime? = null,
    var expireTime: LocalDateTime? = null,
    var priceBase: BigDecimal? = null,
    var priceSell: BigDecimal? = null,
    var employeeId: UUID? = null,
    var paymentStatus: PaymentStatus? = PaymentStatus.UNPAID,
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()