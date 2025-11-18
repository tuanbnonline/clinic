package vn.vietlife.reportservice.customerlookup.customercard.dto.response

import java.math.BigDecimal
import java.time.LocalDate

interface CustomerCardProjection {
    fun getSerial(): String?
    fun getCardName(): String?
    fun getRegisterCode(): String?
    fun getPayment(): BigDecimal?
    fun getDiscount(): BigDecimal?
    fun getUsageDate(): LocalDate?
}