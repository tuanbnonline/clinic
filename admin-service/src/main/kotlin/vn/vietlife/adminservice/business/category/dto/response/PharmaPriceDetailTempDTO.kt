package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.PharmaPriceHistory
import java.io.Serializable
import java.time.LocalDateTime

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp}
 */
data class PharmaPriceDetailTempDTO(
    var createdAt: LocalDateTime? = null,
    var createdBy: String? = null,
    var lastUpdatedAt: LocalDateTime? = null,
    var lastUpdateBy: String? = null,
    var id: String? = null,
    var cspId: Long? = null,
    var cspName: String? = null,
    var pharmaId: Long? = null,
    var pharmaName: String? = null,
    var typePriceId: Long? = null,
    var typePriceName: String? = null,
    var price: Double? = null,
    var siteId: Long? = null,
    var siteName: String? = null,
    var version: Long? = null
) : Serializable {
    constructor(
        c: PharmaPriceHistory,
        cspName: String?,
        pharmaName: String?,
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
        pharmaId = c.pharmaId,
        pharmaName = pharmaName,
        typePriceId = c.typePriceId,
        typePriceName = typePriceName,
        price = c.price,
        siteId = c.siteId,
        siteName = siteName,
        version = c.version,
    )
}