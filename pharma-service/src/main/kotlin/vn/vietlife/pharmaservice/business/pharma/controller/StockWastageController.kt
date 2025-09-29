package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockWastage.StockWastageRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockWastageService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-wastage")
class StockWastageController(
    private val stockWastageService: StockWastageService,
) {
    @PostMapping
    fun createStockConsumption(@RequestBody request: StockWastageRequest): BaseResponse {
        return BaseResponse(stockWastageService.createStockWastage(request))
    }

    @PutMapping("/{id}")
    fun updateStockConsumption(@PathVariable id: UUID, @RequestBody request: StockWastageRequest): BaseResponse {
        return BaseResponse(stockWastageService.updateStockConsumption(id, request))
    }
}