package vn.vietlife.pharmaservice.business.pharma.service

import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import vn.vietlife.utils.exception.FeignException
import vn.vietlife.utils.feign.common.AdminClient
import java.util.*

@Component
class PharmaConversionRateHelper(
    private val adminClient: AdminClient,
) {
    fun getConversionRate(
        pharmaId: UUID,
        unitId: UUID,
        mapRate: MutableMap<UUID, Double> = mutableMapOf(),
    ): Double {
        val rate = if (mapRate.containsKey(pharmaId)) {
            mapRate[pharmaId]!!
        } else {
            val conversionRate = adminClient.getConversionRate(pharmaId, unitId).run {
                if (status == HttpStatus.OK.value()) this.data!! else {
                    throw FeignException("feignException", "Không lấy được quy đổi đơn vị")
                }
            }
            mapRate[pharmaId] = conversionRate
            conversionRate
        }
        return rate
    }
}