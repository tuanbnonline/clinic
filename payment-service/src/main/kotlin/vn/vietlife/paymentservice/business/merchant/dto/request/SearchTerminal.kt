package vn.vietlife.paymentservice.business.merchant.dto.request

data class SearchTerminal(
    val keyword: String? = null,
    val status: Number? = null,
)
