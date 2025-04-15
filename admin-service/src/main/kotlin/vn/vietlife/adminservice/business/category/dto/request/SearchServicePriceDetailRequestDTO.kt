package vn.vietlife.adminservice.business.category.dto.request

data class SearchServicePriceDetailRequestDTO(
    var keyword: String? = null,
    var groupServiceId: Long? = null,
    var cspId: Long? = null,
) {
}