package vn.vietlife.adminservice.business.category.dto.response

import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import vn.vietlife.adminservice.business.category.entity.ServicePriceHistory
import vn.vietlife.adminservice.business.category.entity.ServicePriceStructure
import java.math.BigDecimal
import java.util.*

data class ServicePriceStructureResponse(
    var id: UUID? = null,
    var servicePriceDetail: UUID? = null,
    var price: BigDecimal? = null,
    var basePrice: BigDecimal? = null,
    var suppliesPrice: BigDecimal? = null,
    var businessPrice: BigDecimal? = null,
    var adminPrice: BigDecimal? = null,
    var otherPrice: BigDecimal? = null,
    var serviceId: UUID? = null,
    var serviceCode: String? = null,
    var serviceName: String? = null,
    var serviceGroupId: UUID? = null,
    var serviceTypeId: UUID? = null,
) {
    constructor(
        servicePriceStructure: ServicePriceStructure?,
        servicePriceHistory: ServicePriceHistory?,
        service: Service?,
        serviceGroup: ServiceGroup?,
    ) : this(
        id = servicePriceStructure?.id,
        servicePriceDetail = servicePriceStructure?.servicePriceDetail ?: servicePriceHistory?.id,
        price = servicePriceStructure?.price ?: servicePriceHistory?.price,
        basePrice = servicePriceStructure?.basePrice ?: servicePriceHistory?.price,
        suppliesPrice = servicePriceStructure?.suppliesPrice,
        businessPrice = servicePriceStructure?.businessPrice,
        adminPrice = servicePriceStructure?.adminPrice,
        otherPrice = servicePriceStructure?.otherPrice,
        serviceId = servicePriceHistory?.serviceId,
        serviceGroupId = serviceGroup?.id,
        serviceTypeId = serviceGroup?.typeId,
        serviceCode = service?.code,
        serviceName = service?.name

    )
}
