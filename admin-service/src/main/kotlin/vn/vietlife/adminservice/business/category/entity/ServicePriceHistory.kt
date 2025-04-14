package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity

@Entity
@Table(name = "sys_service_price_history")
class ServicePriceHistory(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    var cspId: Long? = null,
    var serviceId: Long? = null,
    var typePriceId: Long? = null,
    var price: Double? = null,
    var siteId: Long? = null,
    @Version
    var version: Long? = null,
) : BaseEntity(), ICategory {
}