package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.PharmaPriceHistory
import java.io.Serializable
import java.math.BigDecimal
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp}
 */
data class PharmaPriceDetailTempDTO(
    var id: String? = null,
    var cspId: UUID? = null,
    var cspName: String? = null,
    var pharmaId: UUID? = null,
    var pharmaName: String? = null,
    var typePriceId: UUID? = null,
    var typePriceName: String? = null,
    var price: BigDecimal? = null,
    var siteId: UUID? = null,
    var siteName: String? = null,
    var version: Long? = null,
) : Serializable {
    constructor(
        c: PharmaPriceHistory,
        cspName: String?,
        pharmaName: String?,
        typePriceName: String?,
        siteName: String?
    ) : this(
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