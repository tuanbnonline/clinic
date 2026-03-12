package vn.vietlife.adminservice.business.category.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import java.util.*

data class SearchServicePriceDetailRequestDTO(
    var cspId: UUID,
    var keyword: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceTypeId: UUID? = null,
    var serviceName: String? = null,

    @JsonIgnore
    var priceTypeId: UUID? = null,
    @JsonIgnore
    var siteId: UUID? = null,
)