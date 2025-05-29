package vn.vietlife.paymentservice.business.payment.dto.response

import java.time.LocalDate

interface PaymentWaitingResponse {
    val id: Long?
    val customerCode: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: Long?
    val requestType: Int?
    val amountWaiting: Int?
    val receptionDate: LocalDate?
    val revenueType: String?
}