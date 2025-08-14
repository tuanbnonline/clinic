package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.ServicePriceService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
        @PathVariable id: UUID,
        @Validated @ModelAttribute servicePrice: ServicePriceRequestDTO,
    ): BaseResponse {
        return BaseResponse(servicePriceService.update(id, servicePrice))
    }

    @DeleteMapping("/{id}")
    fun deleteServicePrice(
        @PathVariable id: UUID,
    ): BaseResponse {
        return BaseResponse(servicePriceService.delete(id))
    }

    @GetMapping("/{id}")
    fun getServicePrice(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(servicePriceService.findByIdDetail(id))
    }

    @GetMapping("/search")
    fun search(dto: SearchModel, pageable: Pageable): BaseResponse {
        return BaseResponse(servicePriceService.searchServicePrice(dto, pageable))
    }

    @PostMapping("/{id}/approve")
    fun approveServicePrice(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(servicePriceService.approve(id))
    }

}