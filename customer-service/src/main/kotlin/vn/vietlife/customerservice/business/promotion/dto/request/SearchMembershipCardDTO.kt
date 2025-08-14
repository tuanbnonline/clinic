package vn.vietlife.customerservice.business.promotion.dto.request

import java.util.*

class SearchMembershipCardDTO(
    val membershipCardId: UUID? = null,
    val cardTypeId: UUID? = null,
    val cardCode: String? = null,
    var cardName: String? = null,

    var siteId: String? = null,
)