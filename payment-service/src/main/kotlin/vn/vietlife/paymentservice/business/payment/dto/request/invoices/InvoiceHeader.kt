package vn.vietlife.paymentservice.business.payment.dto.request.invoices

import java.time.LocalDateTime

data class InvoiceHeaderSearchModel(
    var invoiceNumber: String? = null,
    var symbol: String? = null,
    var invoiceDate: LocalDateTime? = null,
    var invoiceBy: String? = null,
    var status: String? = null,
) {
}