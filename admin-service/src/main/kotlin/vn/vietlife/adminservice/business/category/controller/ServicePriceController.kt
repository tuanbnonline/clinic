package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceRequestDTO
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import vn.vietlife.adminservice.business.category.service.impl.ServicePriceService

@RestController
@RequestMapping("/api/v1/service-price")
class ServicePriceController(
    val servicePriceService: ServicePriceService,
) {
    @PostMapping
    fun createServicePrice(@ModelAttribute servicePrice: ServicePriceRequestDTO): ServicePrice {
        return servicePriceService.create(servicePrice)
    }

    @PutMapping("{id}")
    fun updateServicePrice(
        @PathVariable id: String,
        @ModelAttribute servicePrice: ServicePriceRequestDTO,
    ): ServicePrice {
        return servicePriceService.create(servicePrice)
    }

}