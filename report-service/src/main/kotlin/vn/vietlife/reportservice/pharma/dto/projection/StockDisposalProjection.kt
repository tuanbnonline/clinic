package vn.vietlife.reportservice.pharma.dto.projection

import java.math.BigDecimal
import java.time.LocalDate

interface StockDisposalProjection : StockDocumentBaseProjection {
    override val stockDocumentCode: String?
    val storageOutName: String?
    val date: LocalDate?
    val note: String?

    val members: String?
    val chairman: String?
    val secretary: String?

    val totalCostValue: BigDecimal?
    val totalDistinctItem: Int?
    val totalItem: Int?

}

interface StockDisposalItemProjection : StockDocumentDetailBaseProjection {
    val dosageFormName: String?
    val unitUsageName: String?
    val packagingName: String?
    val registerNumber: String?
    val manufacturerName: String?
    val countryName: String?
    val priceCost: BigDecimal?
    override val totalCostValue: BigDecimal?
    val reasonName: String?
}