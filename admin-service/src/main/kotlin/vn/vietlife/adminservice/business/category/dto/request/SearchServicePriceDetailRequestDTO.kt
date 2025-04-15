package vn.vietlife.adminservice.business.category.dto.request

data class SearchServicePriceDetailRequestDTO(
    var keyword: String? = null,
    var groupServiceId: String? = null,
    var cspId: String? = null,
) {
}