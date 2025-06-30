package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate

data class FeeReturnSearchModel(
    val returnNo: String? = null,
    val shiftCode: String? = null,
    val employeeName: String? = null,
    val returnFromDate: LocalDate? = null,
    val returnToDate: LocalDate? = null,
    val customerCode: String? = null,
    val customerName: String? = null,
    val typeReturn: Long? = null,
    val requestType: Long? = null,
    val siteId: Long? = null,
) {
}