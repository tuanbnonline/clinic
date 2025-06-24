package vn.vietlife.outpatientservice.business.register.dto.response.projection

import java.math.BigDecimal
import java.time.LocalDateTime

interface RegisterOrderHistoryProjection {
    fun getRegisterOrderId(): Long?
    fun getRegisterOrderNumber(): String?
    fun getServiceGroupId(): Long?
    fun getServiceGroupName(): String?
    fun getRegisterOrderCreatedBy(): String?
    fun getRegisterOrderCreatedAt(): LocalDateTime?
    fun getServiceName(): String?
    fun getTypePriceId(): Long?
    fun getTypePriceName(): String?
    fun getIsCombo(): Boolean?
    fun getPrice(): BigDecimal?
    fun getQuantity(): Int?
    fun getTotalAmount(): BigDecimal?
    fun getPayment(): BigDecimal?
    fun getFeeStatus(): String?
}