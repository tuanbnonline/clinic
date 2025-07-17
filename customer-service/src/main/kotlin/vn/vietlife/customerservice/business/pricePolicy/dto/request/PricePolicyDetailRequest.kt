package vn.vietlife.customerservice.business.pricePolicy.dto.request

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min

data class PricePolicyDetailRequest(
    var id: Long? = null,
    var pricePolicyId: Long? = null,
    var serviceGroupId: Long? = null,
    var serviceId: Long? = null,
    @Min(value = 0)
    @Max(value = 100)
    var value: Double? = null,
)
