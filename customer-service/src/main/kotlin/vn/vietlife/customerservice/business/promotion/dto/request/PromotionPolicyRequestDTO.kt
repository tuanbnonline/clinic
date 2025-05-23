package vn.vietlife.customerservice.business.promotion.dto.request

data class PromotionPolicyRequestDTO(
    var promotionId: Long? = null,
    var pricePolicyIds: List<Long> = emptyList(),
    var voucherIds: List<Long> = emptyList(),
    var cardIds: List<Long> = emptyList(),
)
