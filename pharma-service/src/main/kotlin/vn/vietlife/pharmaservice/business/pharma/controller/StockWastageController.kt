package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage.SearchStockWastageRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage.StockWastageRegisterServicesRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockwastage.StockWastageRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockWastageService
import vn.vietlife.utils.feign.dto.request.pharma.StockWastageByTestFeignRequest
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

    @PostMapping("/by-test")
    fun createStockWastageByTest(@RequestBody request: StockWastageByTestFeignRequest) =
        BaseResponse(stockWastageService.createStockWastageByTest(request))

    @PutMapping("/{id}")
    fun updateStockWastage(@PathVariable id: UUID, @RequestBody request: StockWastageRequest) =
        BaseResponse(stockWastageService.updateStockWastage(id, request))

    @GetMapping
    fun searchStockWastage(search: SearchStockWastageRequest, pageable: Pageable) =
        BaseResponse(stockWastageService.searchStockWastage(search, pageable))

    @GetMapping("/{id}/details")
    fun getStockWastageDetail(@PathVariable id: UUID) = BaseResponse(stockWastageService.getByIdDetail(id))

    @DeleteMapping("/{id}")
    fun deleteStockWastage(@PathVariable id: UUID) = BaseResponse(stockWastageService.delete(id))

    @PostMapping("/create/by-register-services")
    fun createByRegisterServices(@RequestBody request: StockWastageRegisterServicesRequest) =
        BaseResponse(stockWastageService.createByRegisterServices(request))

    @PostMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) =
        BaseResponse(stockWastageService.completed(id))

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID) =
        BaseResponse(stockWastageService.cancel(id))
}