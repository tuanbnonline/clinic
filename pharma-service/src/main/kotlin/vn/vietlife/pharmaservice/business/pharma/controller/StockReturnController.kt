package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockReturn.SearchStockReturnRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockReturn.StockReturnDetailRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockReturnService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-return")
class StockReturnController(
    private val stockReturnService: StockReturnService,
) {
    @GetMapping
    fun search(search: SearchStockReturnRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(stockReturnService.searchStockReturn(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockReturnService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockReturnService.getByIdDetail(id))
    }

    @PostMapping
    fun createStockReturn(@RequestBody request: StockReturnDetailRequest): BaseResponse {
        return BaseResponse(stockReturnService.createStockReturn(request))
    }

    @PutMapping("/{id}")
    fun updateStockReturn(@PathVariable id: UUID, @RequestBody request: StockReturnDetailRequest): BaseResponse {
        return BaseResponse(stockReturnService.updateStockReturn(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteStockReturn(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockReturnService.delete(id))
    }

    @GetMapping("/available-stock-return")
    fun getAvailableStockReturn(@RequestParam stockNum: String?): BaseResponse {
        return BaseResponse(stockReturnService.getAvailableStockReturn(stockNum))
    }
}