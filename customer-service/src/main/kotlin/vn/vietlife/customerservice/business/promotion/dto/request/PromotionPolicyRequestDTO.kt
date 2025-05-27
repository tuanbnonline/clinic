package vn.vietlife.customerservice.business.promotion.dto.request


data class PromotionPolicyRequestDTO(
    var programId: Long? = null,
    var pricePolicyIds: List<PromotionRegisterTypeRequest> = emptyList(),
    var voucherCodes: List<String> = emptyList(),
    var memcardCodes: List<String> = emptyList(),
)

data class PromotionRegisterTypeRequest(
    var pricePolicyId: Long? = null,
    var priceType: Long? = null,
    var registerType: Long? = null,
)
