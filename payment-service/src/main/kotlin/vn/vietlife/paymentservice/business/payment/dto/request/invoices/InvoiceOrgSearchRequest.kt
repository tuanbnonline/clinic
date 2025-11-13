package vn.vietlife.paymentservice.business.payment.dto.request.invoices

import java.util.*

data class InvoiceOrgSearchRequest(
    var invoiceType: UUID? = null,
    var invoiceOrgName: String? = null,
    var taxNumber: String? = null,
) {
}