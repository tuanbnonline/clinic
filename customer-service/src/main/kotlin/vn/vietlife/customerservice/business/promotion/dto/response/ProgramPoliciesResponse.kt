package vn.vietlife.customerservice.business.promotion.dto.response

data class ProgramPoliciesResponse(
    var vouchers: List<PromotionVoucherResponse>? = null,
    var cards: MutableList<PromotionMembershipResponse>? = null,
    var registerTypes: List<RegisterTypesResponse>? = null,
)

