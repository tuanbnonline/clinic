package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface ServiceInsuranceSearchDataModel {
    val serviceInsuranceId: UUID?
    val patientCode: String?
    val registerCode: String?
    val patientName: String?
    val yearOfBirth: Long?
    val createdAt: LocalDate?
    val totalInsuranceAmount: BigDecimal?
    val registerId: UUID?
//    val siteId: UUID?
    val employee: String?
    val feeType: String?
    val feeNumber: String?
    val status: Boolean?
    val lastUpdatedAt: LocalDate?
}