package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.adminservice.audit.BaseEntity

@Entity
@Table(name = "sys_service_price_detail")
class ServicePriceDetail(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    var cspId: Long? = null,
    var serviceId: Long? = null,
    var typePriceId: Long? = null,
    var price: Double? = null,
    @Version
    var version: Long? = null,
    override var isDeleted: Boolean = false,
) : BaseEntity(), ICategory {
}