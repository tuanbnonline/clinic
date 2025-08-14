package vn.vietlife.outpatientservice.business.register.dto.request

import java.util.*

data class RegisterPolicyRequest(
    var siteId: UUID? = null,
    var registerId: UUID? = null,
    var comboId: UUID? = null,
    var voucherId: UUID? = null,
    var promotionId: UUID? = null,
    var memberCardId: UUID? = null,
    var pricePolicyId: UUID? = null,
) {
}