package vn.vietlife.customerservice.business.promotion.dto.request

import java.time.LocalDateTime

data class MembershipCardSerialRequest(
    var memcardCode: String,
    var docNum: String? = null,
    var issuedDate: LocalDateTime? = null,
    var quantity: Int,
)


