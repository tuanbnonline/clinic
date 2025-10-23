package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.InvoiceType
import vn.vietlife.adminservice.business.category.entity.ReceiptBookStatus
import java.time.LocalDateTime
import java.util.*

interface ReceiptBookSearchDataModel {
    val seriesId: UUID?
    val siteId: UUID?
    val invoiceType: InvoiceType?
    val symbol: String?
    val startNo: Int?
    val endNo: Int?
    val currentNo: Int?
    val status: ReceiptBookStatus?
    val siteName: String?
    val createdAt: LocalDateTime?
}