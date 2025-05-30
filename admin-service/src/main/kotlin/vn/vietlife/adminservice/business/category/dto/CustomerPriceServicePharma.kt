package vn.vietlife.adminservice.business.category.dto

data class CustomerPriceServicePharma(
    val customerType: Long? = null,
    val servicePrices: ServicePharmaPrice? = null,
    val pharmaPrices: ServicePharmaPrice? = null,
) {
}

data class ServicePharmaPrice(
    val priceTypeDefault: Long? = null,
    var priceTypes: List<Long> = ArrayList(),
)