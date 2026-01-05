package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.util.*

@ResourceDef(code = "PHARMA_PRICE_RATE", name = "Tỷ lệ giá dược")
@Entity
@Table(schema = "system", name = "sys_pharma_price_rate")
class PharmaPriceRate(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    override var id: UUID? = null,
    var pharmaType: UUID? = null,
    var pharmaGroup: UUID? = null,
    var minPrice: BigDecimal? = null,
    var maxPrice: BigDecimal? = null,
    var rate: Double? = null,
    var use: String? = null,
    override var isDeleted: Boolean? = false,
) : BaseEntity(), ICategoryCanDelete