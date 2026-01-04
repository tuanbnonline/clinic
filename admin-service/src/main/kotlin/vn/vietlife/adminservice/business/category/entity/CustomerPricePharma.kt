package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import java.util.*

@ResourceDef(code = "CUSTOMER_PRICE_PHARMA", name = "Giá dược khách hàng")
@Entity
@Table(schema = "system", name = "sys_customer_price_pharma")
class CustomerPricePharma(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var customerType: UUID? = null,
    var priceType: UUID? = null,
    var isDefault: Boolean? = null,
) : ICategory