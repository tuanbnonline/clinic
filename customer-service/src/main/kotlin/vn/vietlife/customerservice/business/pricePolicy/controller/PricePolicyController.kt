package vn.vietlife.customerservice.business.pricePolicy.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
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
    fun createPricePolicy(@RequestBody request: PricePolicyGeneralRequest) =
        BaseResponse(pricePolicyService.createPricePolicy(request))

    @PutMapping("/{id}")
    fun updatePricePolicy(@PathVariable id: UUID, @RequestBody request: PricePolicyGeneralRequest) =
        BaseResponse(pricePolicyService.updatePricePolicy(id, request))

    @GetMapping
    fun searchPricePolicy(search: SearchPricePolicyRequest, pageable: Pageable) =
        BaseResponse(pricePolicyService.search(search, pageable))

    @DeleteMapping("/{id}")
    fun deletePricePolicyById(@PathVariable id: UUID) = BaseResponse(pricePolicyService.deletePricePolicy(id))

    @GetMapping("/{id}")
    fun getPricePolicyById(@PathVariable id: UUID) = BaseResponse(pricePolicyService.getById(id))

    @GetMapping("/{id}/details")
    fun getPricePolicyByIdDetail(@PathVariable id: UUID) = BaseResponse(pricePolicyService.getPricePolicyByIdDetail(id))

    @GetMapping("/export")
    fun export(
        searchModel: SearchPricePolicyRequest,
        response: HttpServletResponse
    ) = BaseResponse(pricePolicyService.exportJdbcStreaming(response, searchModel))
}