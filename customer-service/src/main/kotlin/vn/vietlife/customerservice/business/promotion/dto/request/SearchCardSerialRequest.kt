package vn.vietlife.customerservice.business.promotion.dto.request

class SearchCardSerialRequest(
    val membershipId: Long? = null,
    val serial: String? = null,
    var customerId: Long? = null,
)