package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

interface FeeAdvanceResponse {
    val id: UUID?
    val feeAdvanceReason: String?
    val advanceNo: String?
    val feeAdvance: BigDecimal?
    val feeAdvanceTime: LocalDate?
    val fullName: String?
    val feeAdvanceStatus: Boolean?
    val feeAdvanceNo: String?
}