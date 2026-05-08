package vn.vietlife.customerservice.business.saleline.dto.response

import java.util.UUID

data class ListSaleLineLevelResponse(
    var id: UUID? = null,
    var level: Int? = null,
)