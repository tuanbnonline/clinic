package vn.vietlife.customerservice.business.pricePolicy.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.pricePolicy.dto.request.PricePolicyDetailRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyDetailRequest
import vn.vietlife.customerservice.business.pricePolicy.service.PricePolicyDetailService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/price-policy-details")
class PricePolicyDetailController(
    private val pricePolicyDetailService: PricePolicyDetailService
) {
    @PostMapping
    fun createPricePolicyDetail(@Validated @RequestBody request: PricePolicyDetailRequest): BaseResponse {
        return BaseResponse(pricePolicyDetailService.createPricePolicyDetail(request))
    }

    @DeleteMapping("/{id}")
    fun deletePricePolicyDetail(@PathVariable id: Long): BaseResponse {
        return BaseResponse(pricePolicyDetailService.deletePricePolicyDetail(id))
    }

    @GetMapping
    fun searchPricePolicyDetail(search: SearchPricePolicyDetailRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(pricePolicyDetailService.search(search, pageable))
    }

}