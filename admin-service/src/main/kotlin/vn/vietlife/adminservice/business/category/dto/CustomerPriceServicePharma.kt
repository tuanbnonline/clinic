package vn.vietlife.adminservice.business.category.dto

import java.util.*

data class CustomerPriceServicePharma(
    val customerType: UUID? = null,
    val servicePrices: ServicePharmaPrice? = null,
    val pharmaPrices: ServicePharmaPrice? = null,
) {
}

data class ServicePharmaPrice(
    val priceTypeDefault: UUID? = null,
    var priceTypes: List<UUID> = ArrayList(),
)