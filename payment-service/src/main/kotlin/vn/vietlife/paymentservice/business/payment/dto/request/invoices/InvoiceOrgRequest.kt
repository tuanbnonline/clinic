package vn.vietlife.paymentservice.business.payment.dto.request.invoices

import java.util.*

data class InvoiceOrgRequest(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var invoiceType: UUID? = null, //lay tu danh muc dung chung co group = invoice_type
    var taxNumber: String? = null,
    var administrativeUnit: UUID? = null,
    var orgAddress: String? = null,
    var orgFullAddress : String? = null,
    var representativeName : String? = null,
    var phoneNumber : String? = null,
    var email: String? = null,
    var fax: String? = null,
    var bankNumber: String? = null,
    var bankId: UUID? = null,
) {
}