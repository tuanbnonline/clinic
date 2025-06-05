package vn.vietlife.adminservice.business.category.dto.request

import org.jetbrains.annotations.NotNull
import java.math.BigDecimal

data class ServicePriceDetailRequestV2(
    @field:NotNull
    var cspId: Long,
    var version: Long? = null,
    @field:NotNull
    var siteId: Long,
    var mapServiceIdPrice: MutableMap<Long, BigDecimal>? = null,
)
