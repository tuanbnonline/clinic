package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockconsumption.SearchStockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockconsumption.StockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockConsumptionService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*


@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-consumption")
class StockConsumptionController(
    private val stockConsumptionService: StockConsumptionService,
) {

    @GetMapping
    fun searchStockConsumption(searchModel: SearchStockConsumptionRequest, pageable: Pageable)= BaseResponse(stockConsumptionService.searchStockConsumption(searchModel, pageable))

    @PostMapping
    fun createStockConsumption(@RequestBody request: StockConsumptionRequest)= BaseResponse(stockConsumptionService.createStockConsumption(request))

    @PutMapping("/{id}")
    fun updateStockConsumption(@PathVariable id: UUID, @RequestBody request: StockConsumptionRequest)= BaseResponse(stockConsumptionService.updateStockConsumption(id, request))

    @DeleteMapping("/{id}")
    fun deleteStockConsumption(@PathVariable id: UUID)= BaseResponse(stockConsumptionService.delete(id))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID)= BaseResponse(stockConsumptionService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID)= BaseResponse(stockConsumptionService.getByIdDetail(id))

    @PostMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) =
        BaseResponse(stockConsumptionService.completed(id))

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID) =
        BaseResponse(stockConsumptionService.cancel(id))
}