package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceDetail}
 */
data class ServicePriceDetailFullDTO(
    var id: UUID? = null,
    var cspId: UUID? = null,
    var cspName: String? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var unitName: String? = null,
    var typePriceId: UUID? = null,
    var typePriceName: String? = null,
    var price: Double? = null,
//    var siteId: UUID? = null,
//    var siteName: String? = null,
//    var version: Long? = null
) : Serializable {

}

