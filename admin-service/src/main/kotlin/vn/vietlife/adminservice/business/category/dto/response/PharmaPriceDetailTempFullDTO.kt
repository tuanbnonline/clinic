package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceDetail}
 */
data class PharmaPriceDetailTempFullDTO(
    var id: String? = null,
    var cspId: Long? = null,
    var cspName: String? = null,
    var pharmaId: Long? = null,
    var pharmaCode: String? = null,
    var pharmaName: String? = null,
    var unitName: String? = null,
    var typePriceId: Long? = null,
    var typePriceName: String? = null,
    var price: Double? = 0.0,
    var newPrice: Double? = 0.0,
//    var siteId: Long? = null,
//    var siteName: String? = null,
//    var version: Long? = null
) : Serializable {

}

