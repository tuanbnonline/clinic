package vn.vietlife.adminservice.business.category.dto.response

import java.io.Serializable

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.CustomerPriceService}
 */
data class CustomerPriceServiceDTO(
    var id: Long? = null,
    var customerTypeName: Long? = null,
    var priceType: Long? = null,
    var priceTypeName: Long? = null
) : Serializable