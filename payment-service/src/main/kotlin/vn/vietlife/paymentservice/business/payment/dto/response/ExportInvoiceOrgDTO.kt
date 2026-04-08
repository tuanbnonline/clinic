package vn.vietlife.paymentservice.business.payment.dto.response

import java.util.UUID

class ExportInvoiceOrgDTO (

    var index: Int? = 0,
    var id: UUID? = null,
    var code: String? = null,

    var invoiceType: String? = null,
    var invoiceOrgName: String? = null,

    var taxNumber: String? = null,
    var orgAddress: String? = null,

    var representativeName: String? = null,
    var phoneNumber: String? = null,

    var email: String? = null,
    var fax: String? = null,

    var bankNumber: String? = null,
    var bankName: String? = null
)