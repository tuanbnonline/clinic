package vn.vietlife.utils.feign.dto.response.feign

import java.util.UUID

data class RegisterPolicyFeignResponse(
    var id: UUID?,
    var siteId: UUID?,
    var registerId: UUID?,
    var comboId: UUID?,
    var voucherId: UUID?,
    var promotionId: UUID?,
    var memberCardId: UUID?,
    var pricePolicyId: UUID?,
    var serial: String?,
    var refId: UUID?,
    var refValue: String?,
)

