package vn.vietlife.paymentservice.business.payment.dto.response

import java.math.BigDecimal
import java.time.LocalDate

interface FeeAdvanceResponse {
    val feeAdvanceReason: String?
    val advanceNo: String?
    val feeAdvance: BigDecimal?
    val feeAdvanceTime: LocalDate?
    val fullName: String?
}