package vn.vietlife.reportservice.pharma.dto.projection

import java.math.BigDecimal
import java.time.LocalDate

interface StockTransferProjection : StockDocumentBaseProjection {
    override val stockDocumentCode: String?
    val storageOutName: String?
    val date: LocalDate?
    val note: String?

    val totalVatValue: BigDecimal?
    val totalCostValue: BigDecimal?

}

interface StockTransferItemProjection : StockDocumentDetailBaseProjection {
    val dosageFormName: String?
    val unitUsageName: String?
    val packagingName: String?
    val registerNumber: String?
    val manufacturerName: String?
    val countryName: String?
    val priceCost: BigDecimal?
    override val totalCostValue: BigDecimal?
}