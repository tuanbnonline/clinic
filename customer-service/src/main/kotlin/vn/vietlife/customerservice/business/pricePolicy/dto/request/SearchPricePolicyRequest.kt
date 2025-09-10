package vn.vietlife.customerservice.business.pricePolicy.dto.request

import java.util.*

data class SearchPricePolicyRequest(
    val keyword: String? = null,
    val isOverdue: Boolean = false,
    val registerTypeId: UUID? = null,
    val pricePolicyId: UUID? = null,
) {
}