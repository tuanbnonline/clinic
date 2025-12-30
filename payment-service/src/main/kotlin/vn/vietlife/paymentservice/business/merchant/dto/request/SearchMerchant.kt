package vn.vietlife.paymentservice.business.merchant.dto.request

data class SearchMerchant(
    val keyword: String? = null,
    val status: Number? = null,
)
