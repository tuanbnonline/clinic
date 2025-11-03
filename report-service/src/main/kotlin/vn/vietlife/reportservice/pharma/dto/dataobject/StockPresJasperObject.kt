package vn.vietlife.reportservice.pharma.dto.dataobject

import vn.vietlife.reportservice.pharma.dto.projection.StockPresItemProjection
import vn.vietlife.reportservice.pharma.dto.projection.StockPresProjection

data class StockPresJasperObject(
    val general: StockPresProjection? = null,
    val details: List<StockPresItemProjection> = emptyList(),
)
