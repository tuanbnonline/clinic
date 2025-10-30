package vn.vietlife.reportservice.pharma.dto.projection

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface StockForecastProjection : StockDocumentBaseProjection {
    override val stockDocumentCode: String?
    val storageOutName: String?
    val date: LocalDate?
    val note: String?


    val stockPeriodId: String?
    val stockPeriodValue: String?
    val time: String?
    val purposeId: String?
    val storageOrder: String?
    val storageOrderName: String?
    val employeeOrder: String?
    val employeeOrderName: String?
    val pharmaType: String?
    val pharmaTypeName: String?
    val status: String?
    val suggestionDate: String?
    val approveId: String?
    val approveName: String?
    val approveDate: String?
    val approveTime: String?

    val totalCostValue: BigDecimal?
    val totalDistinctItem: Int?
    val totalForecastValue: BigDecimal?
    val totalItem: Int?


}

interface StockForecastItemProjection : StockDocumentDetailBaseProjection {
    val dosageFormName: String?
    val unitUsageName: String?
    val packagingName: String?
    val registerNumber: String?
    val manufacturerName: String?
    val countryName: String?
    val priceCost: BigDecimal?
    override val totalCostValue: BigDecimal?
    val id: UUID?
    val stockForecastingId: UUID?
    override val unitName: String?
    val planning: String?
    val usedQuantity: Int?

    val quantityApproved: Double?
    val stockAmount: Double?
    val stockBase: Double?
}