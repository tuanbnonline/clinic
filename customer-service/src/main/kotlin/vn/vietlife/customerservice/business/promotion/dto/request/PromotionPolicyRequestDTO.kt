package vn.vietlife.customerservice.business.promotion.dto.request

import java.util.*


data class PromotionPolicyRequestDTO(
    var programId: UUID? = null,
    var pricePolicyIds: List<PromotionRegisterTypeRequest> = emptyList(),
    var voucherIds: List<UUID> = emptyList(),
    var memcardIds: List<UUID> = emptyList(),
)

data class PromotionRegisterTypeRequest(
    var priceType: UUID? = null,
    var registerType: UUID? = null,
)
