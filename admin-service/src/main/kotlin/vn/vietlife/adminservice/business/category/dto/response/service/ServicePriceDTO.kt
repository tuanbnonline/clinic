package vn.vietlife.adminservice.business.category.dto.response.service

import java.math.BigDecimal

data class ServicePriceDTO(
    var id: Long? = null,
    var code: String? = null,
    var name: String? = null,
    var serviceGroupId: Long? = null,
    var price: BigDecimal? = null,
) {
}