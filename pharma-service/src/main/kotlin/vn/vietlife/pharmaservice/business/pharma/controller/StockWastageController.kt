package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
    fun createStockWastage(@RequestBody request: StockWastageRequest) =
        BaseResponse(stockWastageService.createStockWastage(request))

    @PutMapping("/{id}")
    fun updateStockWastage(@PathVariable id: UUID, @RequestBody request: StockWastageRequest) =
        BaseResponse(stockWastageService.updateStockWastage(id, request))
}