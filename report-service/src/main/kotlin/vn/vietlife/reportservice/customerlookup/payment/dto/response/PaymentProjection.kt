package vn.vietlife.reportservice.customerlookup.payment.dto.response

import java.math.BigDecimal

interface PaymentProjection {
    fun getRegisterCode(): String?
    fun getServiceName(): String?
    fun getPriceTypeName(): String?
    fun getIsCombo(): String?
    fun getFeePriceBase(): BigDecimal?
    fun getQuantity(): Double?
    fun getFeeTotalRevenue(): BigDecimal?
    fun getFeeDiscount(): BigDecimal?
    fun getFeeTotalAmount(): BigDecimal?
    fun getFeeInsuranceAmount(): BigDecimal?
    fun getFeePaid(): BigDecimal?
    fun getFeeStatus(): String?
}