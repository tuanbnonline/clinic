package vn.vietlife.paymentservice.business.payment.dto.request.invoices

import vn.vietlife.paymentservice.business.payment.entity.InvoiceDetail
import vn.vietlife.paymentservice.business.payment.entity.InvoiceFee
import vn.vietlife.paymentservice.business.payment.entity.InvoiceHeader

class InvoiceRequest(
    val invoice: InvoiceHeader,
    val invoiceFees: List<InvoiceFee>,
    val invoiceItems: List<InvoiceDetail>
) {
}