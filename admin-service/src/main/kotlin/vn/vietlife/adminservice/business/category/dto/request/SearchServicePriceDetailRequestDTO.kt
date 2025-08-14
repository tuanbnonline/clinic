package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SearchServicePriceDetailRequestDTO(
    var keyword: String? = null,
    var serviceGroupId: UUID? = null,
    var cspId: UUID,
    var serviceTypeId: UUID? = null,
) {
}