package vn.vietlife.adminservice.business.category.dto.request

import java.util.*

data class SearchPharmaPriceDetailRequestDTO(
    var keyword: String? = null,
    var pharmaGroupId: UUID? = null,
    var cspId: UUID,
    var pharmaTypeId: UUID? = null,
)

