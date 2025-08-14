package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.CustomerPriceService
import java.io.Serializable
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.CustomerPriceService}
 */
data class CustomerPriceServiceMoreInfoResponse(
    var id: UUID? = null,
    var customerType: UUID? = null,
    var priceType: UUID? = null,
    var priceTypeName: String? = null,
    var isDefault: Boolean? = null
) : Serializable {
    constructor(c: CustomerPriceService, priceTypeName: String?) : this(
        id = c.id,
        customerType = c.customerType,
        priceType = c.priceType,
        priceTypeName = priceTypeName,
        isDefault = c.isDefault,
    )
}