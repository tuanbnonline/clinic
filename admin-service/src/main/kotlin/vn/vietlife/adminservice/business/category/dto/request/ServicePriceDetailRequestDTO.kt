package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.ServicePriceDetail
import vn.vietlife.adminservice.business.category.entity.ServicePriceDetailTemp
import java.math.BigDecimal
import java.util.*

data class ServicePriceDetailRequestDTO(
    //priceMatrix[serviceId][priceTypeId] = price
    var priceMatrix: Map<UUID, Map<UUID, BigDecimal>> = mutableMapOf(),
    var cspId: UUID? = null,
    var version: Long? = null,
    var siteId: UUID? = null,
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

