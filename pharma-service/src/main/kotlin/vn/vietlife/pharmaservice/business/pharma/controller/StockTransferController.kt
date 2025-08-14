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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer.SearchStockTransferRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockTransfer.StockTransferDetailRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockTransferService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-transfer")
class StockTransferController(
    private val stockTransferService: StockTransferService,
) {
    @GetMapping
    fun search(search: SearchStockTransferRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(stockTransferService.searchStockTransfer(search, pageable))
    }


    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockTransferService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockTransferService.getByIdDetail(id))
    }

    @PostMapping
    fun createStockTransfer(@RequestBody request: StockTransferDetailRequest): BaseResponse {
        return BaseResponse(stockTransferService.createStockTransfer(request))
    }

    @PutMapping("/{id}")
    fun updateStockTransfer(@PathVariable id: UUID, @RequestBody request: StockTransferDetailRequest): BaseResponse {
        return BaseResponse(stockTransferService.updateStockTransfer(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteStockTransfer(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockTransferService.delete(id))
    }
}