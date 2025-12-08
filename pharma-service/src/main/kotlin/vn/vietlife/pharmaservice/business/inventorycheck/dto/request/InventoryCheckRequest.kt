package vn.vietlife.pharmaservice.business.inventorycheck.dto.request

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class InventoryCheckRequest(
    var general: InventoryCheckGeneralRequest = InventoryCheckGeneralRequest(),
    var members: MutableList<InventoryCheckMemberRequest> = mutableListOf(),
    var details: MutableList<InventoryCheckDetailRequest> = mutableListOf(),
)

data class InventoryCheckGeneralRequest(
    var id: UUID? = null,
    var storageId: UUID? = null,
    var periodId: UUID? = null,
    var plannedDate: LocalDate? = null,
    var actualDate: LocalDate? = null,
    var purpose: String? = null,
    var conclusion: String? = null,
    var isProcessed: Boolean? = false,
)

data class InventoryCheckMemberRequest(
    var id: UUID? = null,
    var employeeId: UUID? = null,
    var position: UUID? = null,
    var representativeId: UUID? = null,
)

data class InventoryCheckDetailRequest(
    var id: UUID? = null,
    var pharmaId: UUID? = null,
    var batchNumber: String? = null,
    var storageId: UUID? = null,
    var unitId: UUID? = null,
    var bookQuantity: BigDecimal? = null,
    var actualQuantity: BigDecimal? = null,
    var differenceQuantity: BigDecimal? = null,
)
