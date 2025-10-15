package vn.vietlife.reportservice.pharma.dto.dataobject

import vn.vietlife.reportservice.pharma.dto.projection.StockClearanceItemProjection
import vn.vietlife.reportservice.pharma.dto.projection.StockClearanceProjection

data class StockClearanceJasperObject(
    val general: StockClearanceProjection? = null,
    val details: List<StockClearanceItemProjection> = emptyList(),
)
