package vn.vietlife.utils.feign.dto.response.admin

import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import java.util.*

data class InvoiceSeriesFeignResponse (
    var seriesId: UUID? = null,
    var siteId: UUID? = null,
    var invoiceOrgId: UUID? = null,
    var invoiceType: InvoiceType? = null,
    var symbol: String? = null,
    var startNo: Int? = null,
    var endNo: Int? = null,
    var currentNo: Int? = null,
    var status: InvoiceSeriesStatus? = null,
    var priority: Boolean? = false,
)