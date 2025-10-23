package vn.vietlife.reportservice.pharma.dto.projection

import java.math.BigDecimal
import java.time.LocalDate

interface StockTransferProjection : StockDocumentBaseProjection {
    override val stockDocumentCode: String?
    val storageOutName: String?
    val storageInName: String?
    val date: LocalDate?
    val note: String?


    val importAt: LocalDate?
    val exportAt: LocalDate?
    val phoneNumber: String?
    val goodsReceiver: String?
    val deliveryPerson: String?

    val totalVatValue: BigDecimal?
    val totalCostValue: BigDecimal?
    val totalItem: Int?
    val totalDistinctItem: Int?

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