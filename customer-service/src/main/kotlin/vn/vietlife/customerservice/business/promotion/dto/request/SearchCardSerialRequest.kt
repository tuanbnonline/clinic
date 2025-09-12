package vn.vietlife.customerservice.business.promotion.dto.request

import java.util.*

class SearchCardSerialRequest(
    val membershipId: UUID? = null,
    val serial: String? = null,
    var customerId: UUID? = null,
    var membershipSerialId: UUID? = null,
)