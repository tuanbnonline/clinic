package vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue

import org.jetbrains.annotations.NotNull
import java.util.*

data class GetDetailPatientStockWastageRequest(
    var stockWastageIds: MutableList<UUID> = mutableListOf(),
    @field:NotNull
    var pharmaId: UUID? = null,
)
