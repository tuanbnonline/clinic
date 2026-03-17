package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface FeeReturnResponse {
    val id: UUID?
    val returnNo: String?
    val feeReturn: BigDecimal?
    val feeReturnNo: String?
    val feeReturnReason: String?
    val feeReturnTime: LocalDate?
    val fullName: String?
    val typeReturn: String?
    val feeReturnMethod: String?
}

interface FeeReturnSearchDataModel {
    var feeReturnId: UUID?
    var customerName: String?
    var returnNo: String?
    var feeReturn: BigDecimal?
    var feeReturnReason: UUID?
    var typeReturn: UUID?
    var employee: String?
    val feeReturnMethod: String?
    val typeReturnName: String?
    val reasonReturnName: String?
}