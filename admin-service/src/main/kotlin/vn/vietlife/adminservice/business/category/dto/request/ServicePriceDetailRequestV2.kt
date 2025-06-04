package vn.vietlife.adminservice.business.category.dto.request

import java.math.BigDecimal

data class ServicePriceDetailRequestV2(
    var cspId: Long? = null,
    var version: Long? = null,
    var siteId: Long? = null,
    var mapServiceIdPrice: MutableMap<Long, BigDecimal>? = null,
)
