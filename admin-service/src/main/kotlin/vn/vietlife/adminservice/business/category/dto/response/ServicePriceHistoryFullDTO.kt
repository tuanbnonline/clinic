package vn.vietlife.adminservice.business.category.dto.response

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceHistory}
 */
data class ServicePriceHistoryFullDTO(
    var id: String? = null,
    var cspId: Long? = null,
    var cspName: String? = null,
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var unitName: String? = null,
    var typePriceId: Long? = null,
    var typePriceName: String? = null,
    var price: Double? = 0.0,
    val currPrice: Double? = 0.0,
//    var siteId: Long? = null,
//    var siteName: String? = null,
//    var version: Long? = null
)