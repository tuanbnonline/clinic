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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockClearance.SearchStockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockClearance.StockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockClearanceService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-clearance")
class StockClearanceController(
    private val stockClearanceService: StockClearanceService
) {
    @GetMapping
    fun search(search: SearchStockClearanceRequest, pageable: Pageable) =
        BaseResponse(stockClearanceService.searchStockClearance(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockClearanceService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(stockClearanceService.getByIdDetail(id))

    @PostMapping
    fun createStockClearance(@RequestBody request: StockClearanceRequest) =
        BaseResponse(stockClearanceService.createStockClearance(request))

    @PutMapping("/{id}")
    fun updateStockClearance(@PathVariable id: UUID, @RequestBody request: StockClearanceRequest) =
        BaseResponse(stockClearanceService.updateStockClearance(id, request))

    @DeleteMapping("/{id}")
    fun deleteStockClearance(@PathVariable id: UUID) = BaseResponse(stockClearanceService.delete(id))
}