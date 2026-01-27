package vn.vietlife.adminservice.business.category.dto.response.service

import vn.vietlife.adminservice.business.category.entity.Service
import vn.vietlife.adminservice.business.category.entity.ServiceGroup
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import java.math.BigDecimal
import java.util.*

data class ServicePriceDTO(
    var id: UUID? = null,
    var code: String? = null,
    var name: String? = null,
    var serviceOrderNumber: Int? = null,
    var serviceGroupId: UUID? = null,
    var serviceGroupName: String? = null,
    var serviceGroupOrderNumber: Int? = null,
    var price: BigDecimal? = BigDecimal.ZERO,
    var priceId: UUID? = null,
    var priceTypeId: UUID? = null,
    var priceHistoryId: UUID? = null,
    var maxQuantity: Int? = null
) {
    constructor(service: Service?, serviceGroup: ServiceGroup?, servicePriceDetail: ServicePriceDetail?) : this(
        id = service?.id,
        code = service?.code,
        name = service?.name,
        serviceOrderNumber = service?.orderNum,
        serviceGroupId = service?.serviceGroupId,
        serviceGroupName = serviceGroup?.name,
        serviceGroupOrderNumber = serviceGroup?.orderNum,
        price = servicePriceDetail?.price,
        priceId = servicePriceDetail?.cspId,
        priceTypeId = servicePriceDetail?.typePriceId,
        priceHistoryId = servicePriceDetail?.id,
        maxQuantity = service?.maxQuantity ?: 1,
    )
}