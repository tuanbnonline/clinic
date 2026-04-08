package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "system", name = "sys_service_price_history")
@ResourceDef(code = "SERVICE_PRICE_STRUCTURE", name = "Cơ cấu giá dịch vụ")
class ServicePriceStructure(
    @Id
    var id: UUID? = null,
    var servicePriceDetail: UUID? = null,
    var price: BigDecimal? = null,
    var basePrice: BigDecimal? = null,
    var suppliesPrice: BigDecimal? = null,
    var businessPrice: BigDecimal? = null,
    var adminPrice: BigDecimal? = null,
    var otherPrice: BigDecimal? = null,
) : BaseEntity() {
}