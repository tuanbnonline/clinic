package vn.vietlife.customerservice.business.pricePolicy.dto.request

data class PricePolicyDetailRequest(
    var id: Long? = null,
    var pricePolicyId: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    var value: Double? = null,
)
