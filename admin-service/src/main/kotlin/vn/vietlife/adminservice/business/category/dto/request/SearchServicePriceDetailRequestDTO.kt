package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SearchServicePriceDetailRequestDTO(
    var cspId: UUID,
    var keyword: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceTypeId: UUID? = null,
    var serviceName: String? = null,
)