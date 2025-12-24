package vn.vietlife.utils.feign.dto.request.payment

import java.util.*

data class InvoiceFeeFeignRequest(
    override var id: UUID? = null,
    override var siteId: UUID? = null,
    override var feeId: UUID? = null,
    override var invoiceId: UUID? = null,
) : IInvoiceFee
