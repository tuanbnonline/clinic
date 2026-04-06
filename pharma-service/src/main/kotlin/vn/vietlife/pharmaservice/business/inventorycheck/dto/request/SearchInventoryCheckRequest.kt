package vn.vietlife.pharmaservice.business.inventorycheck.dto.request

import com.fasterxml.jackson.annotation.JsonIgnore
import vn.vietlife.core.constant.pharma.InventoryCheckStatus
import java.time.LocalDate
import java.util.*

data class SearchInventoryCheckRequest(
    val storageId: UUID? = null,
    val code: String? = null,

    var plannedDateFrom: LocalDate? = null,
    var plannedDateTo: LocalDate? = null,

    var actualDateFrom: LocalDate? = null,
    var actualDateTo: LocalDate? = null,
    var status: InventoryCheckStatus? = null,
    @JsonIgnore
    var storageIds: List<UUID>? = emptyList(),
)