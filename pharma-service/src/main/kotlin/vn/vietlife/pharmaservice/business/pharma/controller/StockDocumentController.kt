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
    fun search(search: SearchStockDocumentRequest, pageable: Pageable) =
        BaseResponse(stockDocumentService.search(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockDocumentService.getById(id))

    @PostMapping
    fun create(@Validated @RequestBody body: StockDocumentRequestDTO) = BaseResponse(stockDocumentService.create(body))

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @Validated @RequestBody body: StockDocumentRequestDTO) =
        BaseResponse(stockDocumentService.update(id, body))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID) = BaseResponse(stockDocumentService.delete(id))

    @GetMapping("/purpose-options")
    // QC-CRUD #8: thiếu @RequestParam nên Spring coi List là model attribute
    // -> 500 "No primary or single unique constructor found"
    fun getPurposeOptions(@RequestParam purposes: List<StockDocPurpose>) =
        BaseResponse(stockDocumentService.getPurposeOptionsByCodes(purposes))

    @PostMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) =
        BaseResponse(stockDocumentService.completed(id))
}