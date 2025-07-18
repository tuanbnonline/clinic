package vn.vietlife.customerservice.business.promotion.dto.request

class SearchMembershipCardDTO(
    val membershipCardId: Long? = null,

    val cardTypeId: Long? = null,
    val cardCode: String? = null,
    var cardName: String? = null,

    var siteId: String? = null,
)