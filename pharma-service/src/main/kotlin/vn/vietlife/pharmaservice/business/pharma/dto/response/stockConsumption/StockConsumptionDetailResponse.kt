package vn.vietlife.pharmaservice.business.pharma.dto.response.stockConsumption

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockConsumptionItemProjection
import java.time.LocalDate
import java.util.*

data class StockConsumptionDetailResponse(
    var storageOutId: UUID? = null,
    var deliveryPersonId: UUID? = null,
    var deliveryPerson: String? = null,
    var date: LocalDate? = null,
    var pharmaTypeId: UUID? = null,
    var status: StockDocumentStatus? = null,
    var note: String? = null,

    var items: List<StockConsumptionItemProjection> = emptyList(),
)
