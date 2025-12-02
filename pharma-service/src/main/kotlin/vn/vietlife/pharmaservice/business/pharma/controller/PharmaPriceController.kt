package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.constant.PharmaPriceType
import vn.vietlife.pharmaservice.business.pricestrategy.PriceStrategyInput
import vn.vietlife.pharmaservice.business.pricestrategy.PriceStrategyService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/pharma-price")
class PharmaPriceController(
    private val priceStrategyService: PriceStrategyService,
) {
    @GetMapping
    fun getPharmaPrice(type: PharmaPriceType, input: PriceStrategyInput) = BaseResponse(
        priceStrategyService.calculatePrice(type, input)
    )
}