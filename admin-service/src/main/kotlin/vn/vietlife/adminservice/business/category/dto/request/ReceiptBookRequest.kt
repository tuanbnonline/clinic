package vn.vietlife.adminservice.business.category.dto.request


import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import java.time.LocalDateTime
import java.util.*

data class InvoiceSeriesRequest(
    val seriesId: UUID? = null,
    val invoiceType: InvoiceType? = null,
    val symbol: String? = null,
    val startNo: Int? = null,
    val endNo: Int? = null,
    val siteId: UUID? = null,
    val status: InvoiceSeriesStatus? = null,
    val invoiceOrgId: UUID? = null,
    val priority: Boolean? = false,
)

data class InvoiceSeriesSearchModel(
    var invoiceType: String? = null,
    var status: String? = null,
    var fromDate: LocalDateTime? = null,
    var toDate: LocalDateTime? = null,
)