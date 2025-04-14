package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceDetail}
 */
data class ServicePriceDetailDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdateAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: Long? = null,
    var cspId: Long? = null,
    var serviceId: Long? = null,
    var serviceName: Long? = null,
    var typePriceId: Long? = null,
    var typePriceName: Long? = null,
    var price: Double? = null,
    var version: Long? = null
) : Serializable