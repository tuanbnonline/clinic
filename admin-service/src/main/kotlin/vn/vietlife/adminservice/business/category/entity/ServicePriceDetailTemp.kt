package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(name = "sys_service_price_detail_temp")
class ServicePriceDetailTemp(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var cspId: UUID? = null,
    var serviceId: UUID? = null,
    var typePriceId: UUID? = null,
    var price: BigDecimal? = null,
    var siteId: UUID? = null,
    var version: Long? = null,
) : BaseEntity() {
    fun toServicePriceDetail(): ServicePriceDetail {
        return ServicePriceDetail(
            id = this.id,
            cspId = this.cspId,
            serviceId = this.serviceId,
            typePriceId = this.typePriceId,
            price = this.price,
            siteId = this.siteId,
            version = this.version,
        )
    }

    fun toServicePriceHistory(): ServicePriceHistory {
        return ServicePriceHistory(
            id = this.id,
            cspId = this.cspId,
            serviceId = this.serviceId,
            typePriceId = this.typePriceId,
            price = this.price,
            siteId = this.siteId,
            version = this.version,
        )
    }

}