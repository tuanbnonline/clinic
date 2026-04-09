package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import java.io.Serializable
import java.math.BigDecimal
import java.util.*

/**
 * DTO for {@link vn.vietlife.adminservice.business.category.entity.ServicePriceDetail}
 */
data class ServicePriceDetailFullDTO(
    var id: UUID? = null,
    var cspId: UUID? = null,
    var cspName: String? = null,
    var serviceId: UUID? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
    var serviceTypeId: UUID? = null,
    var serviceTypeName: String? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,

    var unitName: String? = null,
    var typePriceId: UUID? = null,
    var typePriceName: String? = null,
    var price: BigDecimal? = null,
//    var siteId: UUID? = null,
//    var siteName: String? = null,
//    var version: Long? = null
) : Serializable {
    constructor(
        priceDetail: ServicePriceDetail,
        service: Service?,
        unit: Category?,
        priceType: Category?,
        serviceGroup: ServiceGroup?,
        serviceType: Category?,
    ) : this(
        serviceId = priceDetail.serviceId,
        serviceCode = service?.code,
        serviceName = service?.name,
        unitName = unit?.name,
        typePriceId = priceDetail.typePriceId,
        typePriceName = priceType?.name,
        price = priceDetail.price,
        serviceGroupId = service?.serviceGroupId,
        serviceGroupName = serviceGroup?.name,
        serviceTypeId = serviceGroup?.typeId,
        serviceTypeName = serviceType?.name
    )
}

