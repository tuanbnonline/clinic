package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal

@Entity
@Table(name = "sys_service_price_detail_temp")
class ServicePriceDetailTemp(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,
    var cspId: Long? = null,
    var serviceId: Long? = null,
    var typePriceId: Long? = null,
    var price: BigDecimal? = null,
    var siteId: Long? = null,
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