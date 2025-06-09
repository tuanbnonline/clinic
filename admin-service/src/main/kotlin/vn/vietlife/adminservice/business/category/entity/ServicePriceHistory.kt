package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal

@Entity
@Table(name = "sys_service_price_history")
class ServicePriceHistory(
    @Id
    var id: String? = null,
    var cspId: Long? = null,
    var serviceId: Long? = null,
    var typePriceId: Long? = null,
    var price: BigDecimal? = null,
    var siteId: Long? = null,
    var version: Long? = null,
) : BaseEntity() {
}