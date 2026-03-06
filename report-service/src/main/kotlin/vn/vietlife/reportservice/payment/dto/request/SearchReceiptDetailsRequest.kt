package vn.vietlife.reportservice.payment.dto.request

import java.time.LocalDate
import java.util.UUID

data class SearchReceiptDetailsRequest(
    var siteId: UUID? = null,
    var fromDate: LocalDate? = null,
    var toDate: LocalDate? = null,
    var feeNumber: String? = null,
    var registerCode: String? = null,
    var patientName: String? = null,
    var feePaymentMethod: String? = null,
    var feeEmp: String? = null,
    var feePaymentEmp: String? = null,

) {
    fun normalize(): SearchReceiptDetailsRequest = apply {
        if (feeNumber?.isBlank() == true) feeNumber = null
        if (patientName?.isBlank() == true) patientName = null
        if (registerCode?.isBlank() == true) registerCode = null
        if (feePaymentMethod?.isBlank() == true) feePaymentMethod = null
        if (feeEmp?.isBlank() == true) feeEmp = null
        if (feePaymentEmp?.isBlank() == true) feePaymentEmp = null
    }

}