package vn.vietlife.utils.feign.dto.response.admin

import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import java.util.*

data class InvoiceSeriesDetailFeignResponse(
    var seriesId: UUID? = null,
    var siteId: UUID? = null,
    var invoiceOrgId: UUID? = null,

    var invoiceType: InvoiceType? = null,
    var symbol: String? = null,
    var startNo: Int? = null,
    var endNo: Int? = null,
    var currentNo: Int? = null,
    var priority: Boolean? = null,

    var status: InvoiceSeriesStatus? = null,
    var isActive: Boolean? = null,
    var isDeleted: Boolean? = null,

    var orgId: UUID? = null,
    var orgCode: String? = null,
    var orgName: String? = null,
    var orgInvoiceType: UUID? = null,
    var orgTaxNumber: String? = null,
    var orgAdministrativeUnit: UUID? = null,
    var orgOrgAddress: String? = null,
    var orgOrgFullAddress: String? = null,
    var orgRepresentativeName: String? = null,
    var orgPhoneNumber: String? = null,
    var orgEmail: String? = null,
    var orgFax: String? = null,
    var orgBankNumber: String? = null,
    var orgBankId: UUID? = null,
)