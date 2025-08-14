package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.util.*

@Entity
@Table(name = "sys_pharma_price_detail_temp")
class PharmaPriceDetailTemp(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,
    var cspId: UUID? = null,
    var pharmaId: UUID? = null,
    var typePriceId: UUID? = null,
    var price: Double? = null,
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