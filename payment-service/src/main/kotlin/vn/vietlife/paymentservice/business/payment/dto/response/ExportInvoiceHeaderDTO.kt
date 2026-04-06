package vn.vietlife.paymentservice.business.payment.dto.response

import vn.vietlife.core.constant.payment.InvoiceHeaderStatus
import java.time.LocalDateTime
import java.util.UUID

class ExportInvoiceHeaderDTO (

    var index: Int? = 0,
    var invoiceHeaderId: UUID? = null,
    var invoiceNumber: String? = null,

    var buyerName: String? = null,
    var buyerCompany: String? = null,
    var buyerAddress: String? = null,
    var buyerTaxCode: String? = null,
    var buyerBank: String? = null,

    var createdBy: String? = null,
    var status: InvoiceHeaderStatus? = null,
    var statusString: String? = null,
    var createdAt: LocalDateTime? = null,
    var createdAtString: String? = null,
    var symbol: String? = null
)