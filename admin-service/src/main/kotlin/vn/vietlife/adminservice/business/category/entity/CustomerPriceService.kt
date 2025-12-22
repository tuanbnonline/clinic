package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import java.util.*

@Entity
@Table(schema = "system", name = "sys_customer_price_service")
class CustomerPriceService(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var customerType: UUID? = null,
    var priceType: UUID? = null,
    var isDefault: Boolean? = null,
) : ICategory