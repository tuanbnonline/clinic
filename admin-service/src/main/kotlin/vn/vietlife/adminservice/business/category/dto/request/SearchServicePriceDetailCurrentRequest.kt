package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SearchServicePriceDetailCurrentRequest(
    var siteId: UUID? = null,
    var typePriceId: UUID? = null,
    var serviceTypeId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceName: String? = null,
)