package vn.vietlife.utils.feign.dto.response

import vn.vietlife.core.constant.Scope
import java.math.BigDecimal
import java.time.LocalDate
import java.util.*

data class PricePolicyFeignResponse(
    var id: UUID? = null,
    var siteId: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var effectiveDate: LocalDate? = null,
    var expireDate: LocalDate? = null,
    var documentNumber: String? = null,
    var registerTypeId: UUID? = null,
    var priceTypeId: UUID? = null,
    var scope: Scope? = null,
    var maxLimitOutpatient: BigDecimal? = null,
    var maxLimitInpatient: BigDecimal? = null,
    var description: String? = null,
    var isActive: Boolean? = true,
    var isDeleted: Boolean? = false,
)
