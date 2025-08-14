package vn.vietlife.customerservice.business.promotion.dto.request

import java.util.*

class SearchVoucherRequest(
    val voucherTypeId: UUID? = null,
    val voucherCode: String? = null,
    var voucherName: String? = null,
)