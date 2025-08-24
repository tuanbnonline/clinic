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
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockIssue.SearchStockIssueRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockIssue.StockIssueRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockIssueService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-issue")
class StockIssueController(
    private val stockIssueService: StockIssueService,
) {
    @GetMapping
    fun search(search: SearchStockIssueRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(stockIssueService.searchStockIssue(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockIssueService.getById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockIssueService.getByIdDetail(id))
    }

    @PostMapping
    fun createStockIssue(@RequestBody request: StockIssueRequest): BaseResponse {
        return BaseResponse(stockIssueService.createStockIssue(request))
    }

    @PutMapping("/{id}")
    fun updateStockIssue(@PathVariable id: UUID, @RequestBody request: StockIssueRequest): BaseResponse {
        return BaseResponse(stockIssueService.updateStockIssue(id, request))
    }

    @DeleteMapping("/{id}")
    fun deleteStockIssue(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(stockIssueService.delete(id))
    }

    @GetMapping("/purpose-options")
    fun getPurposeOptions(): BaseResponse? {
        return BaseResponse(stockIssueService.getPurposeOptions())
    }

    @GetMapping("/distribute-pharma")
    fun getDistributedPharma(stockRequestId: UUID): BaseResponse {
        return BaseResponse(stockIssueService.getDistributedPharma(stockRequestId))
    }
}