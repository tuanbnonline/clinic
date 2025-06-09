package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.ServicePriceHistory
import java.io.Serializable
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceHistory}
 */
data class ServicePriceHistoryDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: String? = null,
    var cspId: Long? = null,
    var cspName: String? = null,
    var serviceId: Long? = null,
    var serviceName: String? = null,
    var typePriceId: Long? = null,
    var typePriceName: String? = null,
    var price: BigDecimal? = null,
    var siteId: Long? = null,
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
        createdAt = c.createdAt,
        createdBy = c.createdBy,
        lastUpdatedAt = c.lastUpdatedAt,
        lastUpdateBy = c.lastUpdatedBy,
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