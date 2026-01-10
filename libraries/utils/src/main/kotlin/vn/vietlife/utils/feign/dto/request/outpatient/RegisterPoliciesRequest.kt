package vn.vietlife.utils.feign.dto.request.outpatient

import java.util.UUID

data class RegisterPolicyRequest(
    var siteId: UUID? = null,
    var registerId: UUID? = null,
    var comboId: UUID? = null,
    var voucherId: UUID? = null,
    var promotionId: UUID? = null,
    var memberCardId: UUID? = null,
    var pricePolicyId: UUID? = null,
)