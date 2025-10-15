package vn.vietlife.reportservice.pharma.dto.dataobject

import vn.vietlife.reportservice.pharma.dto.projection.StockForecastItemProjection
import vn.vietlife.reportservice.pharma.dto.projection.StockForecastProjection

data class StockForecastJasperObject(
    val general: StockForecastProjection? = null,
    val details: List<StockForecastItemProjection> = emptyList(),
)
