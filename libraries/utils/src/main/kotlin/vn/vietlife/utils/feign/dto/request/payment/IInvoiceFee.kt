package vn.vietlife.utils.feign.dto.request.payment

import java.util.*

interface IInvoiceFee {
    var id: UUID?
    var siteId: UUID?
    var feeId: UUID?
    var invoiceId: UUID?
}