package vn.vietlife.adminservice.business.category.entity

import jakarta.persistence.*
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal

@Entity
@Table(name = "sys_pharma_price_rate")
class PharmaPriceRate(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override var id: Long? = null,
    var pharmaType: Long? = null,
    var pharmaGroup: Long? = null,
    var minPrice: BigDecimal? = null,
    var maxPrice: BigDecimal? = null,
    var rate: Double? = null,
    var use: String? = null,
    override var isDeleted: Boolean? = false,
) : BaseEntity(), ICategoryCanDelete {
}