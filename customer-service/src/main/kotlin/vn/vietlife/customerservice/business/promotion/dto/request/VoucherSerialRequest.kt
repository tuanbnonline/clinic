package vn.vietlife.customerservice.business.promotion.dto.request

import java.time.LocalDateTime

data class VoucherSerialRequest(
    var voucherCode: String,
    var docNum: String? = null,
    var issuedDate: LocalDateTime? = null,
    var quantity: Int,
)


