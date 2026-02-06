package vn.vietlife.customerservice.business.promotion.dto.projection

import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

interface PromotionUsageLogSearchProjection {
    fun getPromotionUsageLogId(): UUID?
    fun getCustomerCode(): String?
    fun getCustomerFullName(): String?
    fun getCustomerBirthDate(): LocalDate?
    fun getCustomerAddress(): String?
    fun getCustomerPhone(): String?
    fun getRegisterCode(): String?
    fun getUsageDate(): LocalDate?
    fun getReceiveNumber(): String?
    fun getUsageValue(): BigDecimal?
    fun getDiscountValue(): BigDecimal?
    fun getRealReceiveValue(): BigDecimal?
    fun getVoucherCode(): String?
    fun getCustomerCardCode(): String?
}