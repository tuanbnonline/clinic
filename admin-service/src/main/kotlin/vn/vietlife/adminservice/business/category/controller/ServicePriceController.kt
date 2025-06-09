package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.ServicePriceService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-price")
class ServicePriceController(
    val servicePriceService: ServicePriceService,
) {
    @PostMapping
    fun createServicePrice(@Validated @ModelAttribute servicePrice: ServicePriceRequestDTO): BaseResponse {
        return BaseResponse(servicePriceService.create(servicePrice))
    }

    @PutMapping("/{id}")
    fun updateServicePrice(
        @PathVariable id: Long,
        @Validated @ModelAttribute servicePrice: ServicePriceRequestDTO,
    ): BaseResponse {
        return BaseResponse(servicePriceService.update(id, servicePrice))
    }

    @DeleteMapping("/{id}")
    fun deleteServicePrice(
        @PathVariable id: Long,
    ): BaseResponse {
        return BaseResponse(servicePriceService.delete(id))
    }

    @GetMapping("/{id}")
    fun getServicePrice(@PathVariable id: Long): BaseResponse {
        return BaseResponse(servicePriceService.findByIdDetail(id))
    }

    @GetMapping("/search")
    fun search(dto: SearchModel, pageable: Pageable): BaseResponse {
        return BaseResponse(servicePriceService.searchServicePrice(dto, pageable))
    }

    @PostMapping("/{id}/approve")
    fun approveServicePrice(@PathVariable id: Long): BaseResponse {
        return BaseResponse(servicePriceService.approve(id))
    }

}