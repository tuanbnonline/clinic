package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface InsurancePaymentSearchDataModel {
    val insurancePaymentId: UUID?
    val patientCode: String?
    val registerCode: String?
    val patientName: String?
    val dateOfBirth: String?
    val totalInsuranceAmount: BigDecimal?
    val paidAmount: BigDecimal?
    val paymentDate: LocalDateTime?
    val paymentMethod: String?
    val note: String?
    val status: Boolean?
}