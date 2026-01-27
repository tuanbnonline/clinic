package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue.CalculateStockWastageRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue.GetDetailPatientStockWastageRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue.SearchStockIssueRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockissue.StockIssueRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockIssueService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-issue")
class StockIssueController(
    private val stockIssueService: StockIssueService,
) {
    @GetMapping
    fun search(search: SearchStockIssueRequest, pageable: Pageable) =
        BaseResponse(stockIssueService.searchStockIssue(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockIssueService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(stockIssueService.getByIdDetail(id))

    @PostMapping
    fun createStockIssue(@RequestBody request: StockIssueRequest) =
        BaseResponse(stockIssueService.createStockIssue(request))

    @PutMapping("/{id}")
    fun updateStockIssue(@PathVariable id: UUID, @RequestBody request: StockIssueRequest) =
        BaseResponse(stockIssueService.updateStockIssue(id, request))

    @DeleteMapping("/{id}")
    fun deleteStockIssue(@PathVariable id: UUID) = BaseResponse(stockIssueService.delete(id))

    @GetMapping("/purpose-options")
    fun getPurposeOptions() = BaseResponse(stockIssueService.getPurposeOptions())

    @GetMapping("/distribute-pharma")
    fun getDistributedPharma(stockRequestId: UUID) =
        BaseResponse(stockIssueService.getDistributedPharma(stockRequestId))

    @GetMapping("/patient/unregister-stock-wastage")
    fun getUnregisteredWastage(storageId: UUID, pageable: Pageable) =
        BaseResponse(stockIssueService.getUnregisterStockWastage(storageId, pageable))

    @PostMapping("/patient/calculate-stock-wastage")
    fun calculateStockWastage(@RequestBody request: CalculateStockWastageRequest) =
        BaseResponse(stockIssueService.calculateStockWastage(request))

    @GetMapping("/patient/detail")
    fun getDetailPatientByPharmaIdAndStockWastageIds(request: GetDetailPatientStockWastageRequest) =
        BaseResponse(stockIssueService.getDetailPatientByPharmaIdAndStockWastageIds(request))

    @PostMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) =
        BaseResponse(stockIssueService.completed(id))

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID) =
        BaseResponse(stockIssueService.cancel(id))

    @PostMapping("/{id}/transfer")
    fun transfer(@PathVariable id: UUID) = BaseResponse(stockIssueService.transfer(id))

    @PostMapping("/{id}/approve")
    fun approve(@PathVariable id: UUID) = BaseResponse(stockIssueService.approve(id))

    @PostMapping("/{id}/reject")
    fun reject(@PathVariable id: UUID) = BaseResponse(stockIssueService.approve(id))

    @PostMapping("/{id}/temp")
    fun updateTemp(@PathVariable id: UUID) = BaseResponse(stockIssueService.updateTemp(id))

    @PostMapping("/temp")
    fun createTemp(@PathVariable id: UUID) = BaseResponse(stockIssueService.createTemp(id))
}