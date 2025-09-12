package vn.vietlife.customerservice.business.promotion.dto.request

import java.util.*

class SearchVoucherSerialRequest(
    val voucherCode: String? = null,
    val voucherId: UUID? = null,
    val serial: String? = null,
    val keyword: String? = null,
    var used: Boolean? = null,
    val voucherSerialId: UUID? = null,
)