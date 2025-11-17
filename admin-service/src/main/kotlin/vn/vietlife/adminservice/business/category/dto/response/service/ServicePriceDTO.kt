package vn.vietlife.adminservice.business.category.dto.response.service

import java.math.BigDecimal
import java.util.*

data class ServicePriceDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var serviceGroupId: UUID? = null,
    var price: BigDecimal? = null,
    var priceTypeId: UUID? = null,
    var priceHistoryId: UUID? = null
)