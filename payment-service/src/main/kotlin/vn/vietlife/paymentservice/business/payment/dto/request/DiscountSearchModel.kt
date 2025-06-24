package vn.vietlife.paymentservice.business.payment.dto.request

import java.time.LocalDate

data class DiscountSearchModel(
    val discountNo: String? = null,
    val shiftCode: String? = null,
    val employeeName: String? = null,
    val discountFromDate: LocalDate? = null,
    val discountToDate: LocalDate? = null,
    val customerCode: String? = null,
    val customerName: String? = null,
    val discountType: Long? = null,
    val registerType: Long? = null,
    val siteId: Long? = null,
) {
}