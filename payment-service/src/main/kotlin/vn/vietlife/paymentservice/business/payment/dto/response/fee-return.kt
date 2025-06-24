package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate

interface FeeReturnResponse {
    val id: Long?
    val returnNo: String?
    val feeReturn: BigDecimal?
    val feeReturnNo: String?
    val feeReturnReason: String?
    val feeReturnTime: LocalDate?
    val fullName: String?
    val typeReturn: String?
}

interface FeeReturnSearchDataModel {
    var feeReturnId: Long?
    var customerName: String?
    var returnNo: String?
    var feeReturn: BigDecimal?
    var feeReturnReason: Long?
    var typeReturn: Long?
    var employee: String?
}