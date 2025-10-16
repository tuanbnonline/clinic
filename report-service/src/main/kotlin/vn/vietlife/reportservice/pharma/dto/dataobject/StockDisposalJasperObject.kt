package vn.vietlife.reportservice.pharma.dto.dataobject

import vn.vietlife.reportservice.pharma.dto.projection.StockDisposalItemProjection
import vn.vietlife.reportservice.pharma.dto.projection.StockDisposalProjection

data class StockDisposalJasperObject(
    val general: StockDisposalProjection? = null,
    val details: List<StockDisposalItemProjection> = emptyList(),
)
