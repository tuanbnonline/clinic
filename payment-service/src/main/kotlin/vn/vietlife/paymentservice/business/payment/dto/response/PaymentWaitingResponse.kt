package vn.vietlife.paymentservice.business.payment.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

interface PaymentWaitingResponse {
    val patientId: Long?
    val customerCode: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: Long?
    val requestType: Int?
    val amountWaiting: Int?
    val receptionDate: LocalDateTime?
    val revenueType: String?
    val registerId: Long?
}

interface PatientInforResponse {
    val patientId: Long?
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
//    val registerStatus: Long?
//    val registerId: Long?
}