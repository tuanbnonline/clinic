package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.PromotionMembership

data class PromotionMembershipResponse(
    var id: Long? = null,
    var programId: Long? = null,
    var membershipCardCode: String? = null,
    var membershipCardName: String? = null,
) {
    constructor(memcard: PromotionMembership, membershipCardName: String?) : this(
        id = memcard.id,
        programId = memcard.programId,
        membershipCardCode = memcard.membershipCardCode,
        membershipCardName = membershipCardName,
    )
}
