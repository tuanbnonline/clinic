package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceDetail}
 */
data class PharmaPriceDetailTempFullDTO(
    var id: String? = null,
    var cspId: UUID? = null,
    var cspName: String? = null,
    var pharmaId: UUID? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var unitName: String? = null,
    var typePriceId: UUID? = null,
    var typePriceName: String? = null,
    var price: Double? = 0.0,
    var newPrice: Double? = 0.0,
//    var siteId: UUID? = null,
//    var siteName: String? = null,
//    var version: Long? = null
) : Serializable {

}

