package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.InvoiceType
import vn.vietlife.adminservice.business.category.entity.ReceiptBookStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.*

data class ReceiptBookRequest(
    val id: UUID? = null,
    val invoiceType: InvoiceType? = null,
    val symbol: String? = null,
    val startNo: Int? = null,
    val endNo: Int? = null,
    val siteId: UUID? = null,
    val status: ReceiptBookStatus? = null,
)

data class ReceiptBookSearchModel(
    var invoiceType: InvoiceType? = null,
    var status: ReceiptBookStatus? = null,
    var fromDate: LocalDateTime? = null,
    var toDate: LocalDateTime? = null,
)