package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.CustomerPriceService
import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.CustomerPriceService}
 */
data class CustomerPriceServiceDTO(
    var id: Long? = null,
    var customerTypeName: String? = null,
    var priceType: Long? = null,
    var priceTypeName: String? = null
) : Serializable {
    constructor(c: CustomerPriceService, customerTypeName: String?, priceTypeName: String?) : this(
        id = c.id,
        customerTypeName = customerTypeName,
        priceType = c.priceType,
        priceTypeName = priceTypeName,
    )
}