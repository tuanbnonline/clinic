package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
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
    var unitName: String? = null,
    var unitId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
    var serviceTypeId: UUID? = null,
    var serviceTypeName: String? = null,
) : Serializable {
    constructor(service: Service, price: BigDecimal?) : this(
        id = service.id,
        name = service.name,
        code = service.code,
        price = price,
    )

    constructor(
        service: Service,
        price: BigDecimal?,
        serviceGroup: ServiceGroup?,
        serviceType: Category?,
        unit: Category?,
    ) : this(
        service, price
    ) {
        this.unitName = unit?.name
        this.unitId = unit?.id
        this.serviceGroupId = serviceGroup?.id
        this.serviceGroupName = serviceGroup?.name
        this.serviceTypeId = serviceType?.id
        this.serviceTypeName = serviceType?.name
    }
}