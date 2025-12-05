package vn.vietlife.pharmaservice.business.inventorycheck.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*


data class InventoryCheckResponse(
    var general: InventoryCheckGeneralResponse = InventoryCheckGeneralResponse(),
    var members: MutableList<InventoryCheckMemberResponse> = mutableListOf(),
    var details: MutableList<InventoryCheckDetailResponse> = mutableListOf(),
)

data class InventoryCheckGeneralResponse(
    var id: UUID? = null,
    var storageId: UUID? = null,
    var periodId: UUID? = null,
    var plannedDate: LocalDate? = null,
    var actualDate: LocalDate? = null,
    var purpose: String? = null,
    var conclusion: String? = null,
    var hasAttachment: Boolean? = null,
    var isProcessed: Boolean? = false,
)

data class InventoryCheckMemberResponse(
    var id: UUID? = null,
    var employeeId: UUID? = null,
    var position: UUID? = null,
    var representativeId: UUID? = null,
)

data class InventoryCheckDetailResponse(
    var id: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: UUID? = null,
    var storageId: UUID? = null,
    var unitId: UUID? = null,
    var bookQuantity: BigDecimal? = null,
    var actualQuantity: BigDecimal? = null,
    var differenceQuantity: BigDecimal? = null,
)
