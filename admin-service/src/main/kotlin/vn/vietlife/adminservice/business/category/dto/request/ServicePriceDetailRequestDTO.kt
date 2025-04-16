package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail

data class ServicePriceDetailRequestDTO(
    //priceMatrix[serviceId][priceTypeId] = price
    var priceMatrix: Map<Long, Map<Long, Double>> = mutableMapOf(),
    var cspId: Long? = null,
    var version: Long? = null,
    var siteId: Long? = null,
) {
    fun toServicePriceDetail(): List<ServicePriceDetail> {
        return priceMatrix.flatMap { (serviceId, typePriceMap) ->
            typePriceMap.map { (typePriceId, price) ->
                ServicePriceDetail(
                    cspId = this.cspId,
                    serviceId = serviceId,
                    version = this.version,
                    siteId = this.siteId,
                    price = price,
                    typePriceId = typePriceId
                )
            }
        }
    }

}

