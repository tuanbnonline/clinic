package vn.vietlife.utils.feign.dto.response.customer

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class VoucherSerialFeignResponse(
    var id: UUID? = null,
    var voucherId: UUID? = null,
    var voucherPublishId: UUID? = null,
    var serial: String? = null,
    var used: Boolean? = null,
    var customerId: UUID? = null,
    var customerCode: String? = null,
    var customerPhoneNumber: String? = null,
    var refDoc: String? = null,
    var date: LocalDateTime? = null,
    var docNum: String? = null,
    var issuedDate: LocalDate? = null,
)
