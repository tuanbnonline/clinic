package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "invoice_series")
class InvoiceSeries (
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var seriesId: UUID? = null,
    var siteId: UUID? = null,
    var issuingUnitId: UUID? = null,

    @Enumerated(EnumType.STRING)
    var invoiceType: InvoiceType? = null,
    var symbol: String? = null,
    var startNo: Int? = null,
    var endNo: Int? = null,
    var currentNo: Int? = null,

    @Enumerated(EnumType.STRING)
    var status: InvoiceSeriesStatus? = null,
    ) : BaseEntity() {
}

enum class InvoiceSeriesStatus(val value: String) {
    ACTIVE("Hoạt động"),
    CLOSED("Không hoạt động"),
    EXPIRED("Hết hạn");

    companion object {
        fun toMap(): Map<String, String> {
            return InvoiceSeriesStatus.entries.associate { it.name to it.value }
        }
    }
}

enum class InvoiceType(val value: String) {
    ADDED_VALUE("Giá trị gia tăng"),
    SELL("Bán hàng"),
    SALE_PUBLIC_ASSETS("Bán tài sản công"),
    SALE_NATIONAL_RESERVE("Bán hàng dữ trữ quốc gia"),
    ELECTRONIC_WAREHOUSE_RELEASE("Chứng từ điện tử xuất kho"),
    OTHER("Khác");
    companion object {
        fun toMap(): Map<String, String> {
            return InvoiceType.entries.associate { it.name to it.value }
        }
    }

}


