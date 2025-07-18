package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockDrugDisposal.SearchStockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockDrugDisposal.StockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockDrugDisposalService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/stock-drug-disposal")
class StockDrugDisposalController(
    private val stockDrugDisposalService: StockDrugDisposalService,
) {
    @GetMapping
    fun search(search: SearchStockDrugDisposalRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(stockDrugDisposalService.searchStockDrugDisposal(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockDrugDisposalService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockDrugDisposalService.getByIdDetail(id))
    }

    @PostMapping
    fun createStockDrugDisposal(@RequestBody request: StockDrugDisposalRequest): BaseResponse {
        return BaseResponse(stockDrugDisposalService.createStockDrugDisposal(request))
    }

    @PutMapping("/{id}")
    fun updateStockDrugDisposal(@PathVariable id: Long, @RequestBody request: StockDrugDisposalRequest): BaseResponse {
        return BaseResponse(stockDrugDisposalService.updateStockDrugDisposal(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteStockDrugDisposal(@PathVariable id: Long): BaseResponse {
        return BaseResponse(stockDrugDisposalService.delete(id))
    }
}