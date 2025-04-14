package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceHistory}
 */
data class ServicePriceHistoryDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var cspId: Long? = null,
    var cspName: String? = null,
    var serviceId: Long? = null,
    var serviceName: String? = null,
    var typePriceId: Long? = null,
    var typePriceName: String? = null,
    var price: Double? = null,
    var version: Long? = null
) : Serializable