package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockClearance.SearchStockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockClearance.StockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockClearanceService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-clearance")
class StockClearanceController(
    private val stockClearanceService: StockClearanceService
) {
    @GetMapping
    fun search(search: SearchStockClearanceRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(stockClearanceService.searchStockClearance(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockClearanceService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockClearanceService.getByIdDetail(id))
    }

    @PostMapping
    fun createStockDrugDisposal(@RequestBody request: StockClearanceRequest): BaseResponse {
        return BaseResponse(stockClearanceService.createStockClearance(request))
    }

    @PutMapping("/{id}")
    fun updateStockDrugDisposal(@PathVariable id: Long, @RequestBody request: StockClearanceRequest): BaseResponse {
        return BaseResponse(stockClearanceService.updateStockClearance(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteStockDrugDisposal(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockClearanceService.delete(id))
    }
}