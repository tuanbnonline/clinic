package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate
import java.util.*

data class FeeReturnSearchModel(
    val returnNo: String? = null,
    val shiftCode: String? = null,
    val employeeName: String? = null,
    val returnFromDate: LocalDate? = null,
    val returnToDate: LocalDate? = null,
    val customerCode: String? = null,
    val customerName: String? = null,
    val typeReturn: UUID? = null,
    val requestType: UUID? = null,
    val siteId: UUID? = null,
) {
}