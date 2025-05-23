package vn.vietlife.customerservice.business.service_customer_combo.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity
@Table(name = "service_customer_combo")
class ServiceCustomerCombo(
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
    var note: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()