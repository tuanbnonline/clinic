package vn.vietlife.paymentservice.business.payment.dto.response

import java.time.LocalDateTime
import java.util.*

interface InvoiceHeaderSearchDataModel {
    var invoiceHeaderId: UUID?
    var invoiceNumber: String?
    var buyerName: String?
    var buyerCompany: String?
    var buyerAddress: String?
    var buyerTaxCode: String?
    var buyerBank: String?
    var createdBy: String?
    var status: String?
    var createdAt: LocalDateTime?
    var symbol: String?
}