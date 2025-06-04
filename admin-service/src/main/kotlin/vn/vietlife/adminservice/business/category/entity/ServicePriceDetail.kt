package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal

@Entity
@Table(name = "sys_service_price_detail")
class ServicePriceDetail(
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