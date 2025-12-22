package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "system", name = "sys_pharma_price_detail_temp")
class PharmaPriceDetailTemp(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,
    var cspId: UUID? = null,
    var pharmaId: UUID? = null,
    var typePriceId: UUID? = null,
    var price: BigDecimal? = null,
    var siteId: UUID? = null,
    var version: Long? = null,
) : BaseEntity() {
    fun toPharmaPriceDetail(): PharmaPriceDetail {
        return PharmaPriceDetail(
            id = this.id,
            cspId = this.cspId,
            pharmaId = this.pharmaId,
            typePriceId = this.typePriceId,
            price = this.price,
            siteId = this.siteId,
            version = this.version,
        )
    }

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