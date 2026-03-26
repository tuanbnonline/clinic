package vn.vietlife.reportservice.pharma.dto.projection

import java.math.BigDecimal
import java.time.LocalDate

interface StockPresProjection : StockDocumentBaseProjection {
    override val stockDocumentCode: String?
    val storageOutName: String?
    val stockDocumentNum: String?
    val date: LocalDate?

    val registerCode: String?
    val patientName: String?
    val patientAge: String?
    val patientAddress: String?
    val totalFinalPayment: BigDecimal?
    val purposeName: String?
    val storageName: String?
}

interface StockPresItemProjection : StockDocumentDetailBaseProjection {
    override val pharmaName: String?
    val strength: String?
    val unit: String?
    val priceSell: BigDecimal?
    override val quantity: Double?
    override val vatValue: BigDecimal?
    override val totalPayment: BigDecimal?
}