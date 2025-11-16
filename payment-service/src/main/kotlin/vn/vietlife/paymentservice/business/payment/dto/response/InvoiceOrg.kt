package vn.vietlife.paymentservice.business.payment.dto.response

import java.util.*

interface InvoiceOrgSearchResponse {
    val id: UUID?
    val invoiceType: String?
    val invoiceOrgName: String?
    val taxNumber: String?
    val orgAddress: String?
    val representativeName: String?
    val phoneNumber: String?
    val email: String?
    val fax: String?
    val bankNumber: String?
    val bankName: String?
}