package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

interface FeeResponse {
    val feeId: Long?
    val feeNumber: String?
}

interface FeeDetailResponse {
    val feeDetailId: Long?
    val feeId: Long?
    val serviceName: String?
    val serviceId: Long?
    val intoMoney: BigDecimal?
}

interface FeeResponseSearchDataModel {
    val customerCode: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: String?
    val patientId: Long?
    val transactionDate: LocalDate?
    val transactionType: String?
    val amount: BigDecimal?
    val profileCode: String?
    val employeeName: String?
}

interface RegisterCompletePaymentSearchDataModel {
    val feeNumber: String?
    val registerCode: String?
    val customerName: String?
    val yearOfBirth: String?
    val gender: Long?
    val feePaymentTotal: BigDecimal?
    val feeDate: LocalDate?
    val feeType: Long?
    val feeStatus: Long?
    val feeEmp: Long?
}

interface RegisterResponse {
    var id: Long?
    var siteId: Long?
    var code: String?
    var patientId: Long?
    var registerType: Long?
    var requestType: Long?
}

interface FeeDiscountRes {
    var discountNo: String?
    var discountReason: Int?
    var discountRef: Long?
    var discountRefNo: String?

}