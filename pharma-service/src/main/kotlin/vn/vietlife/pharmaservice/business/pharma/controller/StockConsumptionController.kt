package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption.SearchStockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockConsumption.StockConsumptionRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockConsumptionService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*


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
    fun updateStockConsumption(@PathVariable id: UUID, @RequestBody request: StockConsumptionRequest): BaseResponse {
        return BaseResponse(stockConsumptionService.updateStockConsumption(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteStockConsumption(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockConsumptionService.delete(id))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockConsumptionService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockConsumptionService.getByIdDetail(id))
    }
}