package vn.vietlife.customerservice.business.pricePolicy.dto.request

data class SearchPricePolicyRequest(
    val keyword: String? = null,
    val isOverdue: Boolean = false,
    val registerTypeId: Long? = null,
) {
}