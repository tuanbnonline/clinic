package vn.vietlife.adminservice.business.category.dto.request

data class SearchPricePresRequestDTO(
    var storageId: String? = null,
    var siteId: String? = null,
    var type: SearchPricePresType,
)

enum class SearchPricePresType {
    RETAIL,
}

