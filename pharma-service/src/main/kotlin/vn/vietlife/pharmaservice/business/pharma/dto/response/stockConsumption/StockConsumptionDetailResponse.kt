package vn.vietlife.pharmaservice.business.pharma.dto.response.stockConsumption

import vn.vietlife.core.constant.pharma.StockDocumentStatus
import vn.vietlife.pharmaservice.business.pharma.dto.response.projection.StockConsumptionItemProjection
import java.time.LocalDate

data class StockConsumptionDetailResponse(
    var storageOutId: Long? = null,
    var deliveryPersonId: Long? = null,
    var deliveryPerson: String? = null,
    var date: LocalDate? = null,
    var pharmaTypeId: Long? = null,
    var status: StockDocumentStatus? = null,
    var note: String? = null,

    var items: List<StockConsumptionItemProjection> = emptyList(),
)
