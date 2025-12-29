package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import java.util.*

interface InvoiceSeriesProjection {
    var seriesId: UUID?
    var siteId: UUID?
    var invoiceOrgId: UUID?

    var invoiceType: InvoiceType?
    var symbol: String?
    var startNo: Int?
    var endNo: Int?
    var currentNo: Int?
    var priority: Boolean?

    var status: InvoiceSeriesStatus?
    var isActive: Boolean?
    var isDeleted: Boolean?

    var orgId: UUID?
    var orgCode: String?
    var orgName: String?
    var orgInvoiceType: UUID?
    var orgTaxNumber: String?
    var orgAdministrativeUnit: UUID?
    var orgOrgAddress: String?
    var orgOrgFullAddress: String?
    var orgRepresentativeName: String?
    var orgPhoneNumber: String?
    var orgEmail: String?
    var orgFax: String?
    var orgBankNumber: String?
    var orgBankId: UUID?
}