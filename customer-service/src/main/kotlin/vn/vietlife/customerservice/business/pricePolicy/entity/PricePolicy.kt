package vn.vietlife.customerservice.business.pricePolicy.entity

import jakarta.persistence.*
import vn.vietlife.core.constant.Scope
import vn.vietlife.utils.audit.BaseEntity
import java.math.BigDecimal
import java.time.LocalDate

@Entity
@Table(name = "price_policy")
class PricePolicy(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var siteId: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var effectiveDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var documentNumber: String? = null,
    var registerTypeId: Long? = null,
    var priceTypeId: Long? = null,
    var scope: Scope? = null,
    var maxLimitOutpatient: BigDecimal? = null,
    var maxLimitInpatient: BigDecimal? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
) : BaseEntity() {
}