package vn.vietlife.customerservice.business.promotion.dto.request


data class PromotionPolicyRequestDTO(
    var programId: Long? = null,
    var pricePolicyIds: List<PromotionRegisterTypeRequest> = emptyList(),
    var voucherIds: List<Long> = emptyList(),
    var memcardIds: List<Long> = emptyList(),
)

data class PromotionRegisterTypeRequest(
    var priceType: Long? = null,
    var registerType: Long? = null,
)
