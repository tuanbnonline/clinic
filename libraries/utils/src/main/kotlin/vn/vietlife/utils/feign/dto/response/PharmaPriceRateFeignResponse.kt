package vn.vietlife.utils.feign.dto.response

import java.math.BigDecimal
import java.util.*

data class PharmaPriceRateFeignResponse(
    var id: UUID? = null,
    var pharmaType: Long? = null,
    var pharmaGroup: Long? = null,
    var minPrice: BigDecimal? = null,
    var maxPrice: BigDecimal? = null,
    var isDeleted: Boolean? = false,
    var rate: Double? = null,
    var use: String? = null,
)
