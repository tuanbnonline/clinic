package vn.vietlife.reportservice.pharma.dto.dataobject

import vn.vietlife.reportservice.pharma.dto.projection.StockConsumptionProjection
import vn.vietlife.reportservice.pharma.dto.projection.StockDocumentDetailBaseProjection

data class StockConsumptionJasperObject(
    val general: StockConsumptionProjection? = null,
    val details: List<StockDocumentDetailBaseProjection> = emptyList(),
)
