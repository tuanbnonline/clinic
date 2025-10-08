package vn.vietlife.reportservice.pharma.dto.dataobject

import vn.vietlife.reportservice.pharma.dto.projection.StockDocumentDetailBaseProjection
import vn.vietlife.reportservice.pharma.dto.projection.StockSupplierProjection

data class StockSupplierJasperObject(
    val general: StockSupplierProjection? = null,
    val details: List<StockDocumentDetailBaseProjection> = emptyList(),
)
