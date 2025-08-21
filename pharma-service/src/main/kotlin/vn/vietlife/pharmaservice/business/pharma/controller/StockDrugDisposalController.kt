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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockDrugDisposal.SearchStockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockDrugDisposal.StockDrugDisposalRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockDrugDisposalService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDrugDisposalService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDrugDisposalService.getByIdDetail(id))
    }

    @PostMapping
    fun createStockDrugDisposal(@RequestBody request: StockDrugDisposalRequest): BaseResponse {
        return BaseResponse(stockDrugDisposalService.createStockDrugDisposal(request))
    }

    @PutMapping("/{id}")
    fun updateStockDrugDisposal(@PathVariable id: UUID, @RequestBody request: StockDrugDisposalRequest): BaseResponse {
        return BaseResponse(stockDrugDisposalService.updateStockDrugDisposal(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteStockDrugDisposal(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockDrugDisposalService.delete(id))
    }
}