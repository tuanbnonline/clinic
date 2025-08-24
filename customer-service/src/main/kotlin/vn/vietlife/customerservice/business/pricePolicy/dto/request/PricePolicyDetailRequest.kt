package vn.vietlife.customerservice.business.pricePolicy.dto.request

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import java.util.*

data class PricePolicyDetailRequest(
    var id: UUID? = null,
    var pricePolicyId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceId: UUID? = null,
    @Min(value = 0)
    @Max(value = 100)
    var value: Double? = null,
)
