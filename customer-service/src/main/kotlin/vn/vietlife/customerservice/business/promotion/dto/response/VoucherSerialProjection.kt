package vn.vietlife.customerservice.business.promotion.dto.response

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

interface VoucherSerialProjection {
    fun getId(): UUID?
    fun getVoucherId(): UUID?
    fun getVoucherPublishId(): UUID?
    fun getSerial(): String?
    fun getUsed(): Boolean?
    fun getCustomerId(): UUID?
    fun getCustomerCode(): String?
    fun getCustomerPhoneNumber(): String?
    fun getRefDoc(): UUID?
    fun getDate(): LocalDateTime?
    fun getDocNum(): String?
    fun getIssuedDate(): LocalDate?
}