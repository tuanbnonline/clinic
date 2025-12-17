package vn.vietlife.pharmaservice.business.pharma.dto.response.stockpres

import vn.vietlife.pharmaservice.business.pharma.entity.StockDocument
import vn.vietlife.pharmaservice.business.pharma.entity.StockDocumentPres

data class ShouldCreateStockDocumentResult(
    val stockDocument: StockDocument,
    val stockDocumentPres: StockDocumentPres,
)