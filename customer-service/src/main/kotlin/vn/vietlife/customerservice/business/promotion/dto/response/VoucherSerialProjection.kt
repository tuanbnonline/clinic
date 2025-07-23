package vn.vietlife.customerservice.business.promotion.dto.response

import java.time.LocalDateTime

interface VoucherSerialProjection {
    fun getId(): Long?
    fun getVoucherId(): Long?
    fun getVoucherPublishId(): Long?
    fun getSerial(): String?
    fun getUsed(): Boolean?
    fun getCustomerId(): Long?
    fun getCustomerCode(): String?
    fun getCustomerPhoneNumber(): String?
    fun getRefDoc(): Long?
    fun getDate(): LocalDateTime?
    fun getDocNum(): String?
    fun getIssuedDate(): LocalDateTime?
}