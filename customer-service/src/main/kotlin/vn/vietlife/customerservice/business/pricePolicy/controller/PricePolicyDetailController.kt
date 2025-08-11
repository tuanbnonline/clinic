package vn.vietlife.customerservice.business.pricePolicy.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.pricePolicy.dto.request.PricePolicyDetailRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyDetailRequest
import vn.vietlife.customerservice.business.pricePolicy.service.PricePolicyDetailService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
    fun deletePricePolicyDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(pricePolicyDetailService.deletePricePolicyDetail(id))
    }

    @GetMapping
    fun searchPricePolicyDetail(search: SearchPricePolicyDetailRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(pricePolicyDetailService.search(search, pageable))
    }

}