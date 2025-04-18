package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceDetail}
 */
data class ServicePriceDetailFullDTO(
    var id: String? = null,
    var cspId: Long? = null,
    var cspName: String? = null,
    var serviceId: Long? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var unitName: String? = null,
    var typePriceId: Long? = null,
    var typePriceName: String? = null,
    var price: Double? = null,
//    var siteId: Long? = null,
//    var siteName: String? = null,
//    var version: Long? = null
) : Serializable {

}

