package vn.vietlife.utils.feign.dto.response.customer

import java.util.*

data class PromotionMembershipEntityFeign(
    var id: UUID? = null,
    var programId: UUID? = null,
    var membershipCardId: UUID? = null,
) {
}