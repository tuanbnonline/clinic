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
    fun search(search: SearchStockDocumentDetailDTO, pageable: Pageable) =
        BaseResponse(stockDocumentDetailService.search(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockDocumentDetailService.getById(id))

    @PostMapping
    fun create(@RequestBody body: StockDocumentDetailRequestDTO) = BaseResponse(stockDocumentDetailService.create(body))

    @PostMapping("/create-multiple")
    fun createMultiple(@RequestBody body: List<StockDocumentDetailRequestDTO>) =
        BaseResponse(stockDocumentDetailService.createMultiple(body))

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody body: StockDocumentDetailRequestDTO) =
        BaseResponse(stockDocumentDetailService.update(id, body))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID) = BaseResponse(stockDocumentDetailService.delete(id))
}