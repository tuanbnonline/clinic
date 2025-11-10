package vn.vietlife.pharmaservice.business.pharma.dto.request.storagestockquantity

import jakarta.validation.constraints.NotBlank
import java.util.*

data class SearchStorageStockQuantity(
    @field:NotBlank
    var storageIds: List<UUID>,
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var keyword: String? = null,
)
