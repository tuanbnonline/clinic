package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.ServicePriceDetailService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-price-details")
class ServicePriceDetailController(
    private val servicePriceDetailService: ServicePriceDetailService,
) {

    @GetMapping("/search")
    fun search(request: SearchServicePriceDetailRequestDTO, pageable: Pageable = Pageable.unpaged()): BaseResponse {
        return BaseResponse(servicePriceDetailService.search(request, pageable))
    }

    @GetMapping("/history")
    fun history(request: SearchServicePriceDetailRequestDTO, pageable: Pageable = Pageable.unpaged()): BaseResponse {
        return BaseResponse(servicePriceDetailService.viewHistory(request, pageable))
    }


    @PostMapping("/save-all")
    fun saveAll(
        @RequestBody dto: ServicePriceDetailRequestDTO
    ): BaseResponse {
        return BaseResponse(servicePriceDetailService.save(dto))
    }
}