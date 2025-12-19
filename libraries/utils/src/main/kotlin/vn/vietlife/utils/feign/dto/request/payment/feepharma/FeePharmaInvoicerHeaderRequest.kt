package vn.vietlife.utils.feign.dto.request.payment.feepharma

import vn.vietlife.utils.feign.dto.request.payment.InvoiceHeaderFeignRequest


data class FeePharmaInvoicerHeaderRequest(
    val invoiceHeader: InvoiceHeaderFeignRequest,
    val details: List<FeePharmaDetailFeignRequest> = emptyList(),
) {
}