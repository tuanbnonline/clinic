package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetail
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp

data class PharmaPriceDetailRequestDTO(
    //priceMatrix[serviceId][priceTypeId] = price
    var priceMatrix: Map<Long, Map<Long, Double>> = mutableMapOf(),
    var cspId: Long? = null,
    var version: Long? = null,
    var siteId: Long? = null,
) {
    fun toPharmaPriceDetail(): List<PharmaPriceDetail> {
        return priceMatrix.flatMap { (pharmaId, typePriceMap) ->
            typePriceMap.map { (typePriceId, price) ->
                PharmaPriceDetail(
                    cspId = this.cspId,
                    pharmaId = pharmaId,
                    version = (this.version ?: 0) + 1,
                    siteId = this.siteId,
                    price = price,
                    typePriceId = typePriceId
                )
            }
        }
    }

    fun toPharmaPriceDetailTemp(): List<PharmaPriceDetailTemp> {
        return priceMatrix.flatMap { (pharmaId, typePriceMap) ->
            typePriceMap.map { (typePriceId, price) ->
                PharmaPriceDetailTemp(
                    cspId = this.cspId,
                    pharmaId = pharmaId,
                    version = (this.version ?: 0) + 1,
                    siteId = this.siteId,
                    price = price,
                    typePriceId = typePriceId
                )
            }
        }
    }

}

