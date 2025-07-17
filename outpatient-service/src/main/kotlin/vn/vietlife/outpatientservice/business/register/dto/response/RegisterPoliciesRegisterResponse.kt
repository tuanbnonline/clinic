package vn.vietlife.outpatientservice.business.register.dto.response

data class RegisterPoliciesRegisterResponse(
    val registerId: Long,
    val voucherIds: List<Long> = emptyList(),
    val memberCardIds: List<Long> = emptyList(),
    val promotionIds: List<Long> = emptyList(),
    val pricePolicyIds: List<Long> = emptyList(),
)
