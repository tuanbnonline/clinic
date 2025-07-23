package vn.vietlife.customerservice.business.promotion.dto.request

import java.time.LocalDate

data class MembershipCardPublishRequest(
    var membershipId: Long,
    var docNum: String? = null,
    var issuedDate: LocalDate? = null,
    var quantity: Long,
)


