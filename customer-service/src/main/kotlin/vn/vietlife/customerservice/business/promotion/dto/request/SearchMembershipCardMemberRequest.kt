package vn.vietlife.customerservice.business.promotion.dto.request

import org.jetbrains.annotations.NotNull
import java.util.*

data class SearchMembershipCardMemberRequest(
    @field:NotNull
    var membershipCardSerialId: UUID? = null,
)
