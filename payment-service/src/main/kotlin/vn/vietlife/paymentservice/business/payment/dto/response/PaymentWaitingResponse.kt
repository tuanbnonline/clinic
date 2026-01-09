package vn.vietlife.paymentservice.business.payment.dto.response

import com.fasterxml.jackson.annotation.JsonProperty
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

interface PaymentWaitingResponse {
    val patientId: UUID?
    val customerCode: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: Long?
    val requestType: UUID?
    val amountWaiting: BigDecimal?
    val receptionDate: LocalDateTime?
    val revenueType: String?
    val registerId: UUID?
    val serviceComboCustomerId: UUID?
    val siteId: UUID?
}

interface PatientInforResponse {
    val patientId: UUID?
    val registerCode: String?
    val customerCode: String?
    val roomDoctor: String?
    val customerName: String?
    val registerDate: LocalDateTime?
    val diseaseName: String?
    val dateOfBirth: String?
    val receptionStaff: String?
    val fullAddress: String?
    val billingStaff: String?
    val insurance: Boolean?
    val patientInsuranceId: UUID?
    val insuranceId: UUID?
    val phoneNumber: String?
    val email: String?
    val idNum: String?
}

interface BuyerResponse {
    val patientId: UUID?
    val feeNumber: String?
    val buyerName: String?
    val buyerEmail: String?
    val buyerPhone: String?
    val buyerCitizenIdNumber: String?
    val buyerAddress: String?
    val buyerBank: String?
    val buyerTaxCode: String?
    val buyerBankAccount: String?
}