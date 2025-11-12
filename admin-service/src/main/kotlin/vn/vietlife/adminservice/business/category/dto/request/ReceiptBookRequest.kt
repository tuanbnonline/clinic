package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.InvoiceSeriesStatus
import vn.vietlife.adminservice.business.category.entity.InvoiceType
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
    val issuingUnitId: UUID? = null,
)

data class InvoiceSeriesSearchModel(
    var invoiceType: String? = null,
    var status: String? = null,
    var fromDate: LocalDateTime? = null,
    var toDate: LocalDateTime? = null,
)