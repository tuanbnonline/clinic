package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate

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
    val feeDate: LocalDate?
    val feeType: String?
    val feePaymentTotal: BigDecimal?
    val feeNumber: String?
    val employee: String?
    val registerId: Long?
    val feeId: Long?
}