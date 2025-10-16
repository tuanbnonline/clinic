package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.ServicePriceDetailRequestV2
import vn.vietlife.adminservice.business.category.service.impl.ServicePriceDetailService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-price-details")
class ServicePriceDetailController(
    private val servicePriceDetailService: ServicePriceDetailService,
) {

    @GetMapping("/search")
    fun search(request: SearchServicePriceDetailRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(servicePriceDetailService.search(request, pageable))
    }

    //Th truoc khi duyet <=> Chua ap dung
    @GetMapping("/search-v2")
    fun searchV2(request: SearchServicePriceDetailRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(servicePriceDetailService.searchV2(request, pageable))
    }

    @GetMapping("/history")
    fun history(request: SearchServicePriceDetailRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(servicePriceDetailService.viewHistory(request, pageable))
    }

    //TH xem sau khi duyet <=> Chưa áp dụng và Đã áp dụng
    @GetMapping("/history-v2")
    fun historyV2(request: SearchServicePriceDetailRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(servicePriceDetailService.searchHistoryV2(request, pageable))
    }


    @PostMapping("/save-all")
    fun saveAll(
        @RequestBody dto: ServicePriceDetailRequestDTO,
    ): BaseResponse {
        return BaseResponse(servicePriceDetailService.save(dto))
    }

    @PostMapping("/save-all-v2")
    fun saveAllV2(
        @RequestBody dto: ServicePriceDetailRequestV2,
    ): BaseResponse {
        return BaseResponse(servicePriceDetailService.saveV2(dto))
    }

    @GetMapping("/get-price")
    fun getPrice(@RequestParam serviceId: UUID, @RequestParam priceTypeId: UUID): BaseResponse {
        return BaseResponse(servicePriceDetailService.getPriceByServiceIdAndPriceTypeId(serviceId, priceTypeId))
    }

    @GetMapping("/get-price-when-payment")
    fun getPriceWhenPayment(@RequestParam registerServiceId: UUID, @RequestParam serviceId: UUID): BaseResponse {
        return BaseResponse(servicePriceDetailService.getServicePriceDetail(registerServiceId, serviceId))
    }

    @GetMapping("/by-service")
    fun getByService(@RequestParam serviceId: UUID): BaseResponse {
        return BaseResponse(servicePriceDetailService.getByService(serviceId))
    }
}