package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp
import java.math.BigDecimal

data class ServicePriceDetailRequestDTO(
    //priceMatrix[serviceId][priceTypeId] = price
    var priceMatrix: Map<Long, Map<Long, BigDecimal>> = mutableMapOf(),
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
                    version = (this.version ?: 0) + 1,
                    siteId = this.siteId,
                    price = price,
                    typePriceId = typePriceId
                )
            }
        }
    }

    fun toServicePriceDetailTemp(): List<ServicePriceDetailTemp> {
        return priceMatrix.flatMap { (serviceId, typePriceMap) ->
            typePriceMap.map { (typePriceId, price) ->
                ServicePriceDetailTemp(
                    cspId = this.cspId,
                    serviceId = serviceId,
                    version = (this.version ?: 0) + 1,
                    siteId = this.siteId,
                    price = price,
                    typePriceId = typePriceId
                )
            }
        }
    }

}

