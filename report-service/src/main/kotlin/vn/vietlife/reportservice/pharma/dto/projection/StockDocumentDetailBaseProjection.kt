package vn.vietlife.reportservice.pharma.dto.projection

import java.math.BigDecimal

interface StockDocumentDetailBaseProjection {
    val pharmaName: String?
    val unitName: String?
    val quantity: Double?
    val price: BigDecimal?
    val vatValue: BigDecimal?
    val totalPayment: BigDecimal?
    val totalCostValue: BigDecimal?
    val description: String?
}