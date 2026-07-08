package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.core.constant.PharmaPriceType
import vn.vietlife.pharmaservice.business.pharma.dto.request.PharmaPriceRequest
import vn.vietlife.pharmaservice.business.pricestrategy.PriceStrategyService
import vn.vietlife.utils.payload.BaseResponse

@RestController("pharmaPriceCalculateController") // P3: tranh trung ten bean voi admin
@RequestMapping("/api/v1/pharma-price/calculate") // P3: tranh ambiguous voi admin PharmaPriceController (endpoint nay hien khong co caller)
class PharmaPriceController(
    private val priceStrategyService: PriceStrategyService,
) {
    @PostMapping
    fun getPharmaPrice(@RequestParam type: PharmaPriceType, @RequestBody request: PharmaPriceRequest) = BaseResponse(
        priceStrategyService.getPrice(type, request)
    )
}