package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption.SearchStockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption.StockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockConsumptionService
import vn.vietlife.utils.payload.BaseResponse


@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-consumption")
class StockConsumptionController(
    private val stockConsumptionService: StockConsumptionService,
) {

    @GetMapping
    fun searchStockConsumption(searchModel: SearchStockConsumptionRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(stockConsumptionService.searchStockConsumption(searchModel, pageable))
    }

    @PostMapping
    fun createStockConsumption(@RequestBody request: StockConsumptionRequest): BaseResponse {
        return BaseResponse(stockConsumptionService.createStockConsumption(request))
    }

    @PutMapping("/{id}")
    fun updateStockConsumption(@PathVariable id: Long, @RequestBody request: StockConsumptionRequest): BaseResponse {
        return BaseResponse(stockConsumptionService.updateStockConsumption(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteStockConsumption(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockConsumptionService.delete(id))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockConsumptionService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockConsumptionService.getByIdDetail(id))
    }
}