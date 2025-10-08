package vn.vietlife.adminservice.business.category.dto.request

import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetail
import vn.vietlife.adminservice.business.category.entity.PharmaPriceDetailTemp
import java.math.BigDecimal
import java.util.*

data class PharmaPriceDetailRequestDTO(
    //priceMatrix[serviceId][priceTypeId] = price
    var priceMatrix: Map<UUID, Map<UUID, BigDecimal>> = mutableMapOf(),
    var cspId: UUID? = null,
    var version: Long? = null,
    var siteId: UUID? = null,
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

