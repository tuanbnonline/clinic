package vn.vietlife.pharmaservice.business.pricestrategy

import vn.vietlife.core.constant.PharmaPriceType
import java.math.BigDecimal

interface PriceStrategy {
    fun supports(type: PharmaPriceType): Boolean
    fun execute(input: PriceStrategyInput): BigDecimal
}
