package vn.vietlife.adminservice.business.category.dto.request

import org.jetbrains.annotations.NotNull
import java.math.BigDecimal
import java.util.*

data class ServicePriceDetailRequestV2(
    @field:NotNull
    var cspId: UUID,
    var version: Long? = null,
    @field:NotNull
    var siteId: UUID,
    var mapServiceIdPrice: MutableMap<UUID, BigDecimal>? = null,
)
