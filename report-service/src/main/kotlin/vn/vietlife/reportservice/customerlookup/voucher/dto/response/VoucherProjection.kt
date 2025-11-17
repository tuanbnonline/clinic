package vn.vietlife.reportservice.customerlookup.voucher.dto.response

import java.math.BigDecimal
import java.time.LocalDate

interface VoucherProjection {
    fun getSerial(): String?
    fun getVoucherName(): String?
    fun getUsageDate(): LocalDate?
    fun getUsagePayment(): BigDecimal?
    fun getDiscount(): BigDecimal?
    fun getTotal(): BigDecimal?
    fun getRegisterCode(): String?
}