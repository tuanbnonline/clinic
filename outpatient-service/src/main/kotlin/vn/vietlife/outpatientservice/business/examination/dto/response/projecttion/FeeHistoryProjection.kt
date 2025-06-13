package vn.vietlife.outpatientservice.business.examination.dto.response.projecttion

import java.math.BigDecimal
import java.time.LocalDateTime

interface FeeHistoryProjection {
    fun getFeeType(): String?
    fun getName(): String?
    fun getPrescribeTime(): LocalDateTime?
    fun getPrescriber(): String?
    fun getQuantity(): Long?
    fun getPrice(): BigDecimal?
    fun getTotalAmount(): BigDecimal?
    fun getDiscountAmount(): BigDecimal?
    fun getPaymentAmount(): BigDecimal?
    fun getPaymentStatus(): String?
    fun getFeeNumber(): LocalDateTime?
    fun getPaymentTime(): String?
    fun getUsageStatus(): Int?
}