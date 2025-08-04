package vn.vietlife.customerservice.business.promotion.dto.request

class SearchVoucherSerialRequest(
    val voucherCode: String? = null,
    val voucherId: Long? = null,
    val serial: String? = null,
    val keyword: String? = null,
    var used: Boolean? = null,
)