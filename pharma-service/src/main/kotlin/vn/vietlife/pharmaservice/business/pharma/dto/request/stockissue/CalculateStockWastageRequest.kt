package vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue

import java.util.*

data class CalculateStockWastageRequest(
    var stockWastageIds: MutableList<UUID> = mutableListOf(),
)
