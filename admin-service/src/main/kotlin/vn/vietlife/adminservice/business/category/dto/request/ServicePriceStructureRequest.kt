package vn.vietlife.adminservice.business.category.dto.request

import java.math.BigDecimal
import java.util.*

data class ServicePriceStructureRequest(
    var items: List<ServicePriceStructureItemRequest> = emptyList(),
)

data class ServicePriceStructureItemRequest(
    //Những cái chỉnh sửa sẽ có id
    var id: UUID? = null,
    var servicePriceDetail: UUID? = null,
    var price: BigDecimal? = null,
    var basePrice: BigDecimal? = null,
    var suppliesPrice: BigDecimal? = null,
    var businessPrice: BigDecimal? = null,
    var adminPrice: BigDecimal? = null,
    var otherPrice: BigDecimal? = null,
)
