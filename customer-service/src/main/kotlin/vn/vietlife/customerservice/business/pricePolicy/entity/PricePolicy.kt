package vn.vietlife.customerservice.business.pricePolicy.entity

import jakarta.persistence.*
import org.hibernate.annotations.Type
import vn.vietlife.core.config.enum.ScopeEnumType
import vn.vietlife.core.constant.Scope
import vn.vietlife.utils.abac.ResourceDef
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

@ResourceDef(code = "PRICE_POLICY", name = "Chính sách giá")
@Entity
@Table(schema = "hms", name = "price_policy")
class PricePolicy(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null,
    var siteId: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var effectiveDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var documentNumber: String? = null,
    var registerTypeId: UUID? = null,
    var priceTypeId: UUID? = null,
    @Type(ScopeEnumType::class)
    @Column(columnDefinition = "hms.scope")
    var scope: Scope? = null,
    var maxLimitOutpatient: BigDecimal? = null,
    var maxLimitInpatient: BigDecimal? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity()