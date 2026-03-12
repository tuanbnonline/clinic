package vn.vietlife.adminservice.business.category.controller

import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.*
import vn.vietlife.adminservice.business.category.service.impl.ServicePriceDetailService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-price-details")
class ServicePriceDetailController(
    private val servicePriceDetailService: ServicePriceDetailService,
) {

    @GetMapping("/search")
    fun search(request: SearchServicePriceDetailRequestDTO, pageable: Pageable) =
        BaseResponse(servicePriceDetailService.search(request, pageable))

    //Th truoc khi duyet <=> Chua ap dung
    @GetMapping("/search-v2")
    fun searchV2(request: SearchServicePriceDetailRequestDTO, pageable: Pageable) =
        BaseResponse(servicePriceDetailService.searchV2(request, pageable))

    //Th truoc khi duyet <=> Chua ap dung
    @GetMapping("/search-v3")
    fun searchV3(request: SearchServicePriceDetailRequestDTO, pageable: Pageable) =
        BaseResponse(servicePriceDetailService.searchV3(request, pageable))

    @GetMapping("/history")
    fun history(request: SearchServicePriceDetailRequestDTO, pageable: Pageable) =
        BaseResponse(servicePriceDetailService.viewHistory(request, pageable))

    //TH xem sau khi duyet <=> Chưa áp dụng và Đã áp dụng
    @GetMapping("/history-v2")
    fun historyV2(request: SearchServicePriceDetailRequestDTO, pageable: Pageable) =
        BaseResponse(servicePriceDetailService.searchHistoryV2(request, pageable))

    //TH xem sau khi duyet <=> Chưa áp dụng và Đã áp dụng
    @GetMapping("/history-v3")
    fun historyV3(request: SearchServicePriceDetailRequestDTO, pageable: Pageable) =
        BaseResponse(servicePriceDetailService.searchHistoryV3(request, pageable))

    @PostMapping("/save-all")
    fun saveAll(
        @Valid @RequestBody dto: ServicePriceDetailRequestDTO,
    ) = BaseResponse(servicePriceDetailService.save(dto))

    @PostMapping("/save-all-v2")
    fun saveAllV2(
        @Valid @RequestBody dto: ServicePriceDetailRequestV2,
    ) = BaseResponse(servicePriceDetailService.saveV2(dto))

    @PostMapping("/save-all-v3")
    fun saveAllV3(
        @Valid @RequestBody dto: ServicePriceDetailRequestV3,
    ) = BaseResponse(servicePriceDetailService.saveV3(dto))

    @GetMapping("/get-price")
    fun getPrice(@RequestParam serviceId: UUID, @RequestParam priceTypeId: UUID) =
        BaseResponse(servicePriceDetailService.getPriceByServiceIdAndPriceTypeId(serviceId, priceTypeId))

    @GetMapping("/get-price-when-payment")
    fun getPriceWhenPayment(@RequestParam registerServiceId: UUID, @RequestParam serviceId: UUID) =
        BaseResponse(servicePriceDetailService.getServicePriceDetail(registerServiceId, serviceId))

    @GetMapping("/by-service")
    fun getByService(@RequestParam serviceId: UUID) = BaseResponse(servicePriceDetailService.getByService(serviceId))

    @GetMapping("/current")
    fun searchPriceCurrent(searchModel: SearchServicePriceDetailCurrentRequest, pageable: Pageable) =
        BaseResponse(servicePriceDetailService.searchCurrent(searchModel, pageable))

    //Lấy tất cả service type service group của bảng giá hiện tại theo searchModel
    @GetMapping("/current/service-type-service-group")
    fun getAllServiceTypeServiceGroupCurrent(searchModel: SearchServicePriceDetailCurrentRequest) =
        BaseResponse(servicePriceDetailService.getAllServiceTypeServiceGroupCurrent(searchModel))

    //Lấy tất cả service và giá theo SearchModel, dùng để chọn dịch vụ khi popup
    @GetMapping("/services")
    fun getAllServices(searchModel: SearchServicePriceDetailRequestDTO) =
        BaseResponse(servicePriceDetailService.getAllServices(searchModel))

    //Lấy tất cả service type service group của bảng giá hiện tại theo searchModel
    @GetMapping("/history/service-type-service-group")
    fun getAllServiceTypeServiceGroupHistory(searchModel: SearchServicePriceDetailHistoryRequest) =
        BaseResponse(servicePriceDetailService.getAllServiceTypeServiceGroupHistory(searchModel))
}