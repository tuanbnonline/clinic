package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import java.time.LocalDateTime
import java.util.UUID

class ExportInvoiceSeriesDTO (

    var index: Int? = 0,
    var seriesId: UUID? = null,
    var siteId: UUID? = null,
    var invoiceTypeEnum: InvoiceType? = null,
    var invoiceType: String? = null,
    var symbol: String? = null,
    var startNo: Int? = null,
    var endNo: Int? = null,
    var currentNo: Int? = null,
    var status: InvoiceSeriesStatus? = null,
    var statusString: String? = null,
    var siteName: String? = null,
    var createdAt: LocalDateTime? = null,
    var createdAtString: String? = null,
    var invoiceOrgName: String? = null,
    var invoiceOrgId: UUID? = null,
    var priority: Boolean? = null,
)