package vn.vietlife.reportservice.pharma.dto.dataobject

import vn.vietlife.reportservice.pharma.dto.projection.StockTransferItemProjection
import vn.vietlife.reportservice.pharma.dto.projection.StockTransferProjection

data class StockTransferJasperObject(
    val general: StockTransferProjection? = null,
    val details: List<StockTransferItemProjection> = emptyList(),
)
