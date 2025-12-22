package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@Entity
@Table(schema = "system", name = "sys_pharma_price_history")
class PharmaPriceHistory(
    @Id
    var id: String? = null,
    var cspId: UUID? = null,
    var pharmaId: UUID? = null,
    var typePriceId: UUID? = null,
    var price: BigDecimal? = null,
    var siteId: UUID? = null,
    var version: Long? = null,
) : BaseEntity()