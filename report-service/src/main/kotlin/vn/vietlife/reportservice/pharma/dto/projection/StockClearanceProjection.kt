package vn.vietlife.reportservice.pharma.dto.projection

import java.math.BigDecimal
import java.time.LocalDate

interface StockClearanceProjection : StockDocumentBaseProjection {
    override val stockDocumentCode: String?
    val storageOutName: String?
    val date: LocalDate?
    val note: String?

    val unitPurchaseName: String?
    val contractNumber: String?
    val unitPhoneNumber: String?
    val unitAddress: String?
    val approverName: String?
    val createdByName: String?
    val reason: String?

    val totalItem: Int?
    val totalDistinctItem: Int?
    val totalCostValue: BigDecimal?
    val totalPaymentValue: BigDecimal?
}

interface StockClearanceItemProjection : StockDocumentDetailBaseProjection {
    val dosageFormName: String?
    val unitUsageName: String?
    val packagingName: String?
    val registerNumber: String?
    val manufacturerName: String?
    val countryName: String?
    val priceCost: BigDecimal?
    val priceSell: BigDecimal?
    override val totalCostValue: BigDecimal?
    override val totalPayment: BigDecimal?
}