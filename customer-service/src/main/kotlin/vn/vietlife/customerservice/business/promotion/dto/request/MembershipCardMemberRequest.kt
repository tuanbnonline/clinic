package vn.vietlife.customerservice.business.promotion.dto.request

import org.jetbrains.annotations.NotNull
import vn.vietlife.customerservice.business.promotion.entity.MembershipCardMember
import java.util.*

data class MembershipCardMemberRequest(
    @field:NotNull
    var membershipCardSerialId: UUID? = null,
    @field:NotNull
    var customerId: UUID? = null,
    @field:NotNull
    var relationId: UUID? = null,
) {
    fun toMemberShipCardMember(): MembershipCardMember {
        return MembershipCardMember(
            membershipCardSerialId = membershipCardSerialId,
            customerId = customerId,
            isMainCustomer = false,
            relationId = relationId,
        )
    }
}
