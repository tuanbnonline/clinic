package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.CustomerPriceService
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.CustomerPriceService}
 */
data class CustomerPriceServiceDTO(
    var id: UUID? = null,
    var customerTypeName: String? = null,
    var priceType: UUID? = null,
    var priceTypeName: String? = null
) : Serializable {
    constructor(c: CustomerPriceService, customerTypeName: String?, priceTypeName: String?) : this(
        id = c.id,
        customerTypeName = customerTypeName,
        priceType = c.priceType,
        priceTypeName = priceTypeName,
    )
}