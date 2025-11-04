package vn.vietlife.reportservice.pharma.dto.projection

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface StockPresFeeProjection {
    val feeNumber: String?
    val feeId: UUID?
    val patientCode: String?
    val registerCode: String?
    val patientName: String?

    val patientGender: String?
    val patientAddress: String?
    val patientAge: Int?

    val paymentTotal: BigDecimal?
    val paymentVAT: BigDecimal?
    val discount: BigDecimal?
    val payment: BigDecimal?
    val paymentDate: LocalDate?
    val paymentEmp: String?

}

interface StockPresFeeItemProjection {
    val pharmaName: String?
    val quantity: Double?
    val priceBase: BigDecimal?
    val totalRevenue: BigDecimal?
}