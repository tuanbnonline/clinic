package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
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
    fun createStockDrugDisposal(@Validated @RequestBody request: StockDrugDisposalRequest) =
        BaseResponse(stockDrugDisposalService.createStockDrugDisposal(request))

    @PutMapping("/{id}")
    fun updateStockDrugDisposal(@PathVariable id: UUID, @Validated @RequestBody request: StockDrugDisposalRequest) =
        BaseResponse(stockDrugDisposalService.updateStockDrugDisposal(id, request))

    @DeleteMapping("/{id}")
    fun deleteStockDrugDisposal(@PathVariable id: UUID) = BaseResponse(stockDrugDisposalService.delete(id))
}