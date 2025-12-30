package vn.vietlife.utils.feign.dto.request.payment


class InvoiceFeignRequest(
    val invoice: InvoiceHeaderFeignRequest,
    val invoiceFees: List<InvoiceFeeFeignRequest>,
    val invoiceItems: List<InvoiceDetailFeignRequest>,
) {
}