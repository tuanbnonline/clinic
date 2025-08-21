package vn.vietlife.customerservice.business.promotion.dto.request

import java.time.LocalDate
import java.util.*

data class MembershipCardPublishRequest(
    var membershipId: UUID,
    var docNum: String? = null,
    var issuedDate: LocalDate? = null,
    var quantity: Long,
)


