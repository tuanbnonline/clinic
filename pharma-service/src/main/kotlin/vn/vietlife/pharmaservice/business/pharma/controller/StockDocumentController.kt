package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.core.constant.StockDocPurpose
import vn.vietlife.pharmaservice.business.pharma.dto.request.SearchStockDocumentRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.StockDocumentRequestDTO
import vn.vietlife.pharmaservice.business.pharma.service.StockDocumentService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/stock-documents")
class StockDocumentController(
    private val stockDocumentService: StockDocumentService,
) {
    @GetMapping
    fun search(search: SearchStockDocumentRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDocumentService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDocumentService.getById(id))
    }

    @PostMapping
    fun create(@Validated @RequestBody body: StockDocumentRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentService.create(body))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @Validated @RequestBody body: StockDocumentRequestDTO): BaseResponse {
        return BaseResponse(stockDocumentService.update(id, body))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDocumentService.delete(id))
    }

    @GetMapping("/purpose-options")
    fun getPurposeOptions(purposes: List<StockDocPurpose>): BaseResponse? {
        return BaseResponse(stockDocumentService.getPurposeOptionsByCodes(purposes))
    }
}