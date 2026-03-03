package vn.vietlife.pharmaservice.business.pricestrategy.impl

import org.springframework.stereotype.Component
import vn.vietlife.core.constant.PharmaPriceType
import vn.vietlife.pharmaservice.business.pricestrategy.PharmaPriceRepository
import vn.vietlife.pharmaservice.business.pricestrategy.PriceStrategy
import vn.vietlife.pharmaservice.business.pricestrategy.PriceStrategyInput
import vn.vietlife.pharmaservice.business.pricestrategy.PurchasePriceInput
import java.math.BigDecimal

@Component
class PurchasePriceStrategy(
    private val pharmaPriceRepository: PharmaPriceRepository,
) : PriceStrategy {

    override fun supports(type: PharmaPriceType): Boolean = type == PharmaPriceType.PURCHASE_PRICE

    override fun execute(input: PriceStrategyInput): BigDecimal {
        return pharmaPriceRepository.getPharmaPriceByPurchasePrice(input as PurchasePriceInput) ?: BigDecimal.ZERO
    }
}