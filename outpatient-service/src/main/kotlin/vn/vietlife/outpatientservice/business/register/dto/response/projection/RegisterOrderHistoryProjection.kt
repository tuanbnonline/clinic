package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface RegisterOrderHistoryProjection {
    fun getRegisterOrderId(): UUID?
    fun getRegisterOrderNumber(): String?
    fun getServiceGroupId(): UUID?
    fun getServiceGroupName(): String?
    fun getRegisterOrderCreatedBy(): String?
    fun getRegisterOrderCreatedAt(): LocalDateTime?
    fun getServiceName(): String?
    fun getTypePriceId(): UUID?
    fun getTypePriceName(): String?
    fun getIsCombo(): Boolean?
    fun getPrice(): BigDecimal?
    fun getQuantity(): Int?
    fun getTotalAmount(): BigDecimal?
    fun getPayment(): BigDecimal?
    fun getFeeStatus(): String?
}