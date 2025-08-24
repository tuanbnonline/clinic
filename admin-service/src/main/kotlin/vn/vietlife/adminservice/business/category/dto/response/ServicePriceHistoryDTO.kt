package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ServicePriceHistory
import java.io.Serializable
import java.math.BigDecimal
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceHistory}
 */
data class ServicePriceHistoryDTO(
    var id: UUID? = null,
    var cspId: UUID? = null,
    var cspName: String? = null,
    var serviceId: UUID? = null,
    var serviceName: String? = null,
    var typePriceId: UUID? = null,
    var typePriceName: String? = null,
    var price: BigDecimal? = null,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var version: Long? = null
) : Serializable {
    constructor(
        c: ServicePriceHistory,
        cspName: String?,
        serviceName: String?,
        typePriceName: String?,
        siteName: String?
    ) : this(
        id = c.id,
        cspId = c.cspId,
        cspName = cspName,
        serviceId = c.serviceId,
        serviceName = serviceName,
        typePriceId = c.typePriceId,
        typePriceName = typePriceName,
        price = c.price,
        siteId = c.siteId,
        siteName = siteName,
        version = c.version,
    )
}