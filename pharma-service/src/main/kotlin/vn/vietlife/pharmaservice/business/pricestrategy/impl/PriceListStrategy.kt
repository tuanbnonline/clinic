package vn.vietlife.pharmaservice.business.pricestrategy.impl

import org.springframework.stereotype.Component
import vn.vietlife.core.constant.PharmaPriceType
import vn.vietlife.pharmaservice.business.pharma.repository.PharmaPriceDummyRepository
import vn.vietlife.pharmaservice.business.pricestrategy.PriceListInput
import vn.vietlife.pharmaservice.business.pricestrategy.PriceStrategy
import vn.vietlife.pharmaservice.business.pricestrategy.PriceStrategyInput
import java.math.BigDecimal

@Component
class PriceListStrategy(
    private val pharmaPriceDummyRepository: PharmaPriceDummyRepository,
) : PriceStrategy {

    override fun supports(type: PharmaPriceType): Boolean = type == PharmaPriceType.PRICE_LIST

    override fun execute(input: PriceStrategyInput): BigDecimal {
        return pharmaPriceDummyRepository.getPharmaPriceByPriceList(input as PriceListInput)
    }

}