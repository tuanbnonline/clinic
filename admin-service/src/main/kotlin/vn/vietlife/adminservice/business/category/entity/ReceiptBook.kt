package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "receipt_book")
class ReceiptBook(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var seriesId: UUID? = null,
    var siteId: UUID? = null,
    var invoiceType: InvoiceType? = null,
    var symbol: String? = null,
    var startNo: Int? = null,
    var endNo: Int? = null,
    var currentNo: Int? = null,
    var status: ReceiptBookStatus? = null,
    ) : BaseEntity() {
}

enum class InvoiceType {
    ADDED_VALUE,
    SELL,
    SALE_PUBLIC_ASSETS,
    SALE_NATIONAL_RESERVE,
    ELECTRONIC_WAREHOUSE_RELEASE,
    OTHER
}

enum class ReceiptBookStatus {
    ACTIVE,
    CLOSED,
    EXPIRED,
}


