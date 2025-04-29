package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_pharma_price_detail")
class PharmaPriceDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,
    var cspId: Long? = null,
    var pharmaId: Long? = null,
    var typePriceId: Long? = null,
    var price: Double? = null,
    var siteId: Long? = null,
    var version: Long? = null,
) : BaseEntity() {
    fun toPharmaPriceHistory(): PharmaPriceHistory {
        return PharmaPriceHistory(
            id = this.id,
            cspId = this.cspId,
            pharmaId = this.pharmaId,
            typePriceId = this.typePriceId,
            price = this.price,
            siteId = this.siteId,
            version = this.version,
        )
    }
}