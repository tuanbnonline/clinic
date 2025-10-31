package vn.vietlife.reportservice.pharma.dto.dataobject

import vn.vietlife.reportservice.pharma.dto.projection.StockPresFeeItemProjection
import vn.vietlife.reportservice.pharma.dto.projection.StockPresFeeProjection

data class StockPresFeeJasperObject(
    val general: StockPresFeeProjection? = null,
    val details: List<StockPresFeeItemProjection> = emptyList(),
)
