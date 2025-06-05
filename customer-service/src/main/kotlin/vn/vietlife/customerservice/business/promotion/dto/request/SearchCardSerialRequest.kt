package vn.vietlife.customerservice.business.promotion.dto.request

class SearchCardSerialRequest(
    val cardCode: String? = null,
    val serial: String? = null,
    var customerId: Long? = null,
)