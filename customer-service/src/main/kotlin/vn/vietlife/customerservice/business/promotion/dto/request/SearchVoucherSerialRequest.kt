package vn.vietlife.customerservice.business.promotion.dto.request

class SearchVoucherSerialRequest(
    val voucherCode: String? = null,
    val serial: String? = null,
    var used: Boolean? = null,
)