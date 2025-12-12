package vn.vietlife.pharmaservice.business.pharma.dto.response.stockinventorycheck

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockInventoryCheckItemProjection
import java.time.LocalDate
import java.util.*

//Chi tiết phiếu điều chuyển
data class StockInventoryCheckResponse(
    var id: UUID? = null,
    var storageOutId: UUID? = null,
    var storageOutName: String? = null,
    var storageInId: UUID? = null,
    var storageInName: String? = null,
    var pharmaTypeId: UUID? = null,
    var pharmaTypeName: String? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,
    var goodsReceiverId: UUID? = null,
    var goodsReceiver: String? = null,
    var date: LocalDate? = null,
    var status: StockDocumentStatus? = null,
    var note: String? = null,
    var items: List<StockInventoryCheckItemProjection> = emptyList(),
    var purposeId: UUID? = null,
    var purposeName: String? = null,
)
