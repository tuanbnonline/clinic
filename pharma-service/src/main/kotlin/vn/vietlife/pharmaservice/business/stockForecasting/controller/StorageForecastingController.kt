package vn.vietlife.pharmaservice.business.stockForecasting.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.SearchForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.dto.request.StockForecastingRequest
import vn.vietlife.pharmaservice.business.stockForecasting.service.StockForecastingService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/storage-forecasting")
class StorageForecastingController(
    private val storageForecastingService: StockForecastingService
) {
    @GetMapping
    fun search(search: SearchForecastingRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(storageForecastingService.search(search, pageable))
    }

    @GetMapping("/{id}/detail")
    fun getDetailById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(storageForecastingService.getByIdDetail(id))
    }

    @PostMapping
    fun createStockForecasting(@Validated @RequestBody request: StockForecastingRequest): BaseResponse {
        return BaseResponse(storageForecastingService.createStockForecasting(request))
    }

    @PutMapping("/{id}")
    fun updateStockForecasting(
        @PathVariable id: Long,
        @Validated @RequestBody request: StockForecastingRequest
    ): BaseResponse {
        return BaseResponse(storageForecastingService.updateStockForecasting(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteStockForecasting(@PathVariable id: Long): BaseResponse {
        return BaseResponse(storageForecastingService.deleteById(id))
    }

    @GetMapping("/quantities")
    fun getQuantityPharma(@RequestParam pharmaId: Long, @RequestParam storageOrder: Long): BaseResponse {
        return BaseResponse(storageForecastingService.getQuantityPharma(pharmaId, storageOrder))
    }

    @GetMapping("/distribute-pharma")
    fun getDistributedPharma(forecastingId: Long, storageOutId: Long): BaseResponse {
        return BaseResponse(storageForecastingService.getDistributedPharma(forecastingId, storageOutId))
    }
}