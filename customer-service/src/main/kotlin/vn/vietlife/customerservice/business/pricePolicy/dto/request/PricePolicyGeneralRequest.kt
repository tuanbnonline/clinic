package vn.vietlife.customerservice.business.pricePolicy.dto.request

import vn.vietlife.core.constant.Scope
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class PricePolicyGeneralRequest(
    var id: UUID? = null,
    var siteId: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var documentNumber: String? = null,
    var effectiveDate: LocalDate? = null,
    var registerTypeId: UUID? = null,
    var priceTypeId: UUID? = null,
    var expireDate: LocalDate? = null,
    var scope: Scope? = null,
    var maxLimitOutpatient: BigDecimal? = null,
    var maxLimitInpatient: BigDecimal? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
)
