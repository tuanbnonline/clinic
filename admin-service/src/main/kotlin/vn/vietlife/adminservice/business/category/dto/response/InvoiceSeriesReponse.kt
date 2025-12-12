package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import java.time.LocalDateTime
import java.util.*

interface InvoiceSeriesSearchDataModel {
    val seriesId: UUID?
    val siteId: UUID?
    val invoiceType: InvoiceType?
    val symbol: String?
    val startNo: Int?
    val endNo: Int?
    val currentNo: Int?
    val status: InvoiceSeriesStatus?
    val siteName: String?
    val createdAt: LocalDateTime?
    val invoiceOrgName: String?
    val invoiceOrgId: UUID?
    val priority: Boolean?
}