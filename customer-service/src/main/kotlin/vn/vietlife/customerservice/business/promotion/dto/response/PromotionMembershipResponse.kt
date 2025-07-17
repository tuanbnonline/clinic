package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.PromotionMembership

data class PromotionMembershipResponse(
    var id: Long? = null,
    var programId: Long? = null,
    var membershipCardId: Long? = null,
    var membershipCardName: String? = null,
) {
    constructor(memcard: PromotionMembership, membershipCardName: String?) : this(
        id = memcard.id,
        programId = memcard.programId,
        membershipCardId = memcard.membershipCardId,
        membershipCardName = membershipCardName,
    )
}
