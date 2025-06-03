package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*

@Entity
@Table(name = "sys_customer_price_service")
class CustomerPriceService(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    var customerType: Long? = null,
    var priceType: Long? = null,
    var isDefault: Boolean? = null,
) : ICategory