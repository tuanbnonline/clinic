package vn.vietlife.customerservice.business.pricePolicy.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.pricePolicy.dto.request.PricePolicyGeneralRequest
import vn.vietlife.customerservice.business.pricePolicy.dto.request.SearchPricePolicyRequest
import vn.vietlife.customerservice.business.pricePolicy.service.PricePolicyService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/price-policies")
class PricePolicyController(
    private val pricePolicyService: PricePolicyService
) {

    @PostMapping
    fun createPricePolicy(@RequestBody request: PricePolicyGeneralRequest): BaseResponse {
        return BaseResponse(pricePolicyService.createPricePolicy(request))
    }

    @GetMapping
    fun searchPricePolicy(search: SearchPricePolicyRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(pricePolicyService.search(search, pageable))
    }

    @DeleteMapping("/{id}")
    fun deletePricePolicyById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(pricePolicyService.deletePricePolicy(id))
    }

    @GetMapping("/{id}")
    fun getPricePolicyById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(pricePolicyService.getById(id))
    }

    @GetMapping("/{id}/details")
    fun getPricePolicyByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(pricePolicyService.getPricePolicyByIdDetail(id))
    }

}