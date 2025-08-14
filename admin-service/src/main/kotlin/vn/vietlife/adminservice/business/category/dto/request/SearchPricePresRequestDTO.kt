package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SearchPricePresRequestDTO(
    var storageId: UUID? = null,
    var siteId: UUID? = null,
    var type: SearchPricePresType,
)

enum class SearchPricePresType {
    RETAIL,
}

