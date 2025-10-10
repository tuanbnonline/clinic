package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentDetailDTO
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentDetailRequestDTO
import vn.vietlife.pharmaservice.business.pharma.service.StockDocumentDetailService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/stock-document-details")
class StockDocumentDetailController(
    private val stockDocumentDetailService: StockDocumentDetailService,
) {
    @GetMapping
    fun search(search: SearchStockDocumentDetailDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentDetailService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDocumentDetailService.getById(id))
    }

    @PostMapping
    fun create(@RequestBody body: StockDocumentDetailRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentDetailService.create(body))
    }

    @PostMapping("/create-multiple")
    fun createMultiple(@RequestBody body: List<StockDocumentDetailRequestDTO>): BaseResponse {
        return BaseResponse(stockDocumentDetailService.createMultiple(body))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody body: StockDocumentDetailRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentDetailService.update(id, body))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDocumentDetailService.delete(id))
    }
}