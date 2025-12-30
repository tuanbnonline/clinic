package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import org.springframework.web.multipart.MultipartFile
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockclearance.SearchStockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stockclearance.StockClearanceRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockClearanceService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-clearance")
class StockClearanceController(
    private val stockClearanceService: StockClearanceService,
) {
    @GetMapping
    fun search(search: SearchStockClearanceRequest, pageable: Pageable) =
        BaseResponse(stockClearanceService.searchStockClearance(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockClearanceService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(stockClearanceService.getByIdDetail(id))

    @PostMapping
    fun createStockClearance(@RequestPart request: StockClearanceRequest, @RequestPart file: MultipartFile?) =
        BaseResponse(stockClearanceService.createStockClearance(request, file))

    @PutMapping("/{id}")
    fun updateStockClearance(
        @PathVariable id: UUID,
        @RequestPart request: StockClearanceRequest,
        @RequestPart file: MultipartFile?,
        @RequestPart deleteFile: Boolean = false,
    ) = BaseResponse(stockClearanceService.updateStockClearance(id, request, file, deleteFile))

    @DeleteMapping("/{id}")
    fun deleteStockClearance(@PathVariable id: UUID) = BaseResponse(stockClearanceService.delete(id))

    @PostMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) =
        BaseResponse(stockClearanceService.completed(id))

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID) =
        BaseResponse(stockClearanceService.cancel(id))
}