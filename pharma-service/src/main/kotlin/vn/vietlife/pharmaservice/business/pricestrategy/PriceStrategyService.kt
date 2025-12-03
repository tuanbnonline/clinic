package vn.vietlife.pharmaservice.business.pricestrategy

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import vn.vietlife.core.constant.PharmaPriceType
import vn.vietlife.pharmaservice.business.pharma.dto.request.PharmaPriceRequest
import java.math.BigDecimal

@Service
class PriceStrategyService(
    private val strategies: List<PriceStrategy>,
) {
    @Value("\${his.pharma.price.type}")
    lateinit var priceType: PharmaPriceType

    fun getPrice(type: PharmaPriceType? = null, request: PharmaPriceRequest): BigDecimal {
        val finalType = type ?: priceType
        val strategy = strategies.find { it.supports(finalType) }
            ?: throw IllegalArgumentException("Unsupported price type: $finalType")
        return strategy.execute(request.toInput(finalType))
    }
}