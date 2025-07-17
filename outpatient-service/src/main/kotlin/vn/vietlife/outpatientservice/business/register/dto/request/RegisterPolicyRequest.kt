package vn.vietlife.outpatientservice.business.register.dto.request

data class RegisterPolicyRequest(
    var siteId: Long? = null,
    var registerId: Long? = null,
    var comboId: Long? = null,
    var voucherId: Long? = null,
    var promotionId: Long? = null,
    var memberCardId: Long? = null,
    var pricePolicyId: Long? = null,
) {
}