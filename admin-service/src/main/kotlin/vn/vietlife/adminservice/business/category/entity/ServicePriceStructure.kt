package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "system", name = "sys_service_price_structure")
@ResourceDef(code = "SERVICE_PRICE_STRUCTURE", name = "Cơ cấu giá dịch vụ")
class ServicePriceStructure(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var servicePriceDetail: UUID? = null,
    var price: BigDecimal? = null,
    var basePrice: BigDecimal? = null,
    var suppliesPrice: BigDecimal? = null,
    var businessPrice: BigDecimal? = null,
    var adminPrice: BigDecimal? = null,
    var otherPrice: BigDecimal? = null,
) : BaseEntity() {
    constructor(servicePriceStructure: ServicePriceStructure, servicePriceHistory: ServicePriceHistory?) : this(
        id = servicePriceStructure.id,
        servicePriceDetail = servicePriceStructure.servicePriceDetail,
        price = servicePriceStructure.price,
        basePrice = servicePriceStructure.basePrice ?: servicePriceHistory?.price,
        suppliesPrice = servicePriceStructure.suppliesPrice,
        businessPrice = servicePriceStructure.businessPrice,
        adminPrice = servicePriceStructure.adminPrice,
        otherPrice = servicePriceStructure.otherPrice,
    )
}