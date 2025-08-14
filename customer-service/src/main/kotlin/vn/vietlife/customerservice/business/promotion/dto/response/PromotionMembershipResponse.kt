package vn.vietlife.customerservice.business.promotion.dto.response

import vn.vietlife.customerservice.business.promotion.entity.PromotionMembership
import java.util.*

data class PromotionMembershipResponse(
    var id: UUID? = null,
    var programId: UUID? = null,
    var membershipCardId: UUID? = null,
    var membershipCardName: String? = null,
) {
    constructor(memcard: PromotionMembership, membershipCardName: String?) : this(
        id = memcard.id,
        programId = memcard.programId,
        membershipCardId = memcard.membershipCardId,
        membershipCardName = membershipCardName,
    )
}
