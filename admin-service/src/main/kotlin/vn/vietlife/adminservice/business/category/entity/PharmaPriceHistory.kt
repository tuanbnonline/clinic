package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_pharma_price_history")
class PharmaPriceHistory(
    @Id
    var id: String? = null,
    var cspId: Long? = null,
    var pharmaId: Long? = null,
    var typePriceId: Long? = null,
    var price: Double? = null,
    var siteId: Long? = null,
    var version: Long? = null,
) : BaseEntity() {
}