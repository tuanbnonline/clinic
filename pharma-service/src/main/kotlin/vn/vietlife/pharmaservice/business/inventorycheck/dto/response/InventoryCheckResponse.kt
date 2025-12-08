package vn.vietlife.pharmaservice.business.inventorycheck.dto.response

import vn.vietlife.core.constant.pharma.InventoryCheckStatus
import vn.vietlife.utils.feign.dto.response.file.AttachmentFeignResponse
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*


data class InventoryCheckResponse(
    var general: InventoryCheckGeneralResponse = InventoryCheckGeneralResponse(),
    var members: MutableList<InventoryCheckMemberProjection> = mutableListOf(),
    var details: MutableList<InventoryCheckDetailProjection> = mutableListOf(),
)

data class InventoryCheckGeneralResponse(
    var id: UUID? = null,
    var code: String? = null,
    var status: InventoryCheckStatus? = null,
    var attachment: AttachmentFeignResponse? = null,
    var storageId: UUID? = null,
    var periodId: UUID? = null,
    var plannedDate: LocalDate? = null,
    var actualDate: LocalDate? = null,
    var purpose: String? = null,
    var conclusion: String? = null,
    var hasAttachment: Boolean? = null,
    var isProcessed: Boolean? = false,
)

interface InventoryCheckMemberProjection {
    var id: UUID?
    var employeeId: UUID?
    var employeeCode: String?
    var employeeName: String?
    var position: UUID?
    var positionName: String?
    var representativeId: UUID?
    var representativeName: String?
}


interface InventoryCheckDetailProjection {
    var id: UUID?
    var pharmaId: UUID?
    var pharmaCode: String?
    var pharmaName: String?
    var batchNumber: String?
    var storageId: UUID?
    var storageName: String?
    var unitId: UUID?
    var unitName: String?
    var bookQuantity: BigDecimal?
    var actualQuantity: BigDecimal?
    var differenceQuantity: BigDecimal?
    var docRef: UUID?
    var expireDate: LocalDate?
}
