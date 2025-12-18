package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate
import java.util.*

data class RegisterCompletePaymentSearchModel(
    val specialty: String?,
    val vnInsNum: String?,
    val gender: UUID?,
    val registerCode: String?,
    val customerName: String?,
    val fromDateOfBirth: LocalDate?,
    val toDateOfBirth: LocalDate?,
    val paymentFromDate: LocalDate?,
    val paymentToDate: LocalDate?,
    val requestType: UUID?,
    val customerType: String?,
    val feeEmp: UUID?,
    val medicalStatus: String?,
    val treatmentDirection: String?,
)