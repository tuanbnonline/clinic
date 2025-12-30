package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockdrugdisposal.SearchStockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockdrugdisposal.StockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockDrugDisposalService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-drug-disposal")
class StockDrugDisposalController(
    private val stockDrugDisposalService: StockDrugDisposalService,
) {
    @GetMapping
    fun search(search: SearchStockDrugDisposalRequest, pageable: Pageable) =
        BaseResponse(stockDrugDisposalService.searchStockDrugDisposal(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockDrugDisposalService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(stockDrugDisposalService.getByIdDetail(id))

    @PostMapping
    fun createStockDrugDisposal(
        @Validated @RequestPart request: StockDrugDisposalRequest,
        @RequestPart(required = false) file: MultipartFile?,
    ) =
        BaseResponse(stockDrugDisposalService.createStockDrugDisposal(request, file))

    @PutMapping("/{id}")
    fun updateStockDrugDisposal(
        @PathVariable id: UUID,
        @Validated @RequestPart request: StockDrugDisposalRequest,
        @RequestPart(required = false) file: MultipartFile?,
        @RequestPart(required = false) deleteFile: Boolean = false,

        ) =
        BaseResponse(stockDrugDisposalService.updateStockDrugDisposal(id, request, file, deleteFile))

    @DeleteMapping("/{id}")
    fun deleteStockDrugDisposal(@PathVariable id: UUID) = BaseResponse(stockDrugDisposalService.delete(id))

    @PostMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) =
        BaseResponse(stockDrugDisposalService.completed(id))

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID) =
        BaseResponse(stockDrugDisposalService.cancel(id))
}