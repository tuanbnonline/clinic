package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.core.constant.admin.InvoiceSeriesStatus
import vn.vietlife.core.constant.admin.InvoiceType
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@ResourceDef(code = "INVOICE_SERIES", name = "Quyển biên lai")
@Entity
@Table(schema = "system", name = "invoice_series")
class InvoiceSeries (
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var seriesId: UUID? = null,
    var siteId: UUID? = null,
    var invoiceOrgId: UUID? = null,

    @Enumerated(EnumType.STRING)
    var invoiceType: InvoiceType? = null,
    var symbol: String? = null,
    var startNo: Int? = null,
    var endNo: Int? = null,
    var currentNo: Int? = null,
    var priority: Boolean? = false,

    @Enumerated(EnumType.STRING)
    var status: InvoiceSeriesStatus? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
    ) : BaseEntity() {
}



