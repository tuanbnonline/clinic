package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Service
import java.io.Serializable
import java.math.BigDecimal
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceDetail}
 */
data class ServicePriceServiceResponse(
    var id: UUID? = null,
    var name: String? = null,
    var code: String? = null,
    var price: BigDecimal? = null,
) : Serializable {
    constructor(service: Service, price: BigDecimal?) : this(
        id = service.id,
        name = service.name,
        code = service.code,
        price = price,
    )
}