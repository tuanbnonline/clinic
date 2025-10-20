package vn.vietlife.reportservice.pharma.dto.projection

import java.math.BigDecimal
import java.time.LocalDate

interface StockSupplierProjection : StockDocumentBaseProjection {
    val storageInName: String?
    val storageInAddress: String?

    val supplierName: String?
    val supplierCode: String?
    val currency: String?
    val receiverName: String?
    val invoiceNum: String?
    val date: LocalDate?
    val note: String?

    val totalPaymentValue: BigDecimal?
    val totalVatValue: BigDecimal?
    val totalCostValue: BigDecimal?
    val totalItem: Int?
    val totalDistinctItem: Int?

}

interface StockSupplierItemProjection : StockDocumentDetailBaseProjection {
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
    val pricePurchase: BigDecimal?
    val totalPaymentValue: BigDecimal?
    val totalPurchaseValue: BigDecimal?
    val vatRate: Double?
    val note: String?
}