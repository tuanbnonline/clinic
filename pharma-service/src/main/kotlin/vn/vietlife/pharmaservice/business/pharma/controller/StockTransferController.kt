package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer.SearchStockTransferRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer.StockTransferDetailRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfer.StockTransferItemRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockTransferService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-transfer")
class StockTransferController(
    private val stockTransferService: StockTransferService,
) {
    @GetMapping
    fun search(search: SearchStockTransferRequest, pageable: Pageable) =
        BaseResponse(stockTransferService.searchStockTransfer(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockTransferService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(stockTransferService.getByIdDetail(id))

    @GetMapping("/{id}/items-detail")
    fun getByIdItemsDetail(@PathVariable id: UUID) = BaseResponse(stockTransferService.getStockDocItemsByPsdId(id))

    @PostMapping
    fun createStockTransfer(@RequestBody request: StockTransferDetailRequest) =
        BaseResponse(stockTransferService.createStockTransfer(request))

    @PutMapping("/{id}/update-pharma")
    fun changeQuantityPharma(@PathVariable id: UUID, @Validated @RequestBody body: StockTransferItemRequest) =
        BaseResponse(stockTransferService.changeQuantityPharma(id, body))

    @PostMapping("/{id}/add-pharma")
    fun addPharma(@PathVariable id: UUID, @Validated @RequestBody body: StockTransferItemRequest) =
        BaseResponse(stockTransferService.addPharma(id, body))

    @DeleteMapping("/{id}/delete-pharma")
    fun deletePharma(@PathVariable id: UUID, pharmaId: UUID) =
        BaseResponse(stockTransferService.deletePharma(id, pharmaId))

    @PutMapping("/{id}")
    fun updateStockTransfer(@PathVariable id: UUID, @RequestBody request: StockTransferDetailRequest) =
        BaseResponse(stockTransferService.updateStockTransfer(id, request))

    @DeleteMapping("/{id}")
    fun deleteStockTransfer(@PathVariable id: UUID) = BaseResponse(stockTransferService.delete(id))

    @PostMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) =
        BaseResponse(stockTransferService.completed(id))

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID) =
        BaseResponse(stockTransferService.cancel(id))

    @PostMapping("/{id}/transfer")
    fun transfer(@PathVariable id: UUID) =
        BaseResponse(stockTransferService.transfer(id))

    @PostMapping("/{id}/reject-transfer")
    fun rejectTransfer(@PathVariable id: UUID) =
        BaseResponse(stockTransferService.rejectTransfer(id))

    @PostMapping("/{id}/receive-transfer")
    fun receiveTransfer(@PathVariable id: UUID) =
        BaseResponse(stockTransferService.receiveTransfer(id))

    @GetMapping("/{id}/lack-pharma")
    fun getLackPharma(@PathVariable id: UUID) = BaseResponse(stockTransferService.getLackPharma(id))


    @PostMapping("/from-forecast")
    fun createTransferFromForecast(stockForecastId: UUID) =
        BaseResponse(stockTransferService.createTransferFromForecast(stockForecastId))

    @PostMapping("/from-request")
    fun createTransferFromRequest(stockRequestId: UUID) =
        BaseResponse(stockTransferService.createTransferFromRequest(stockRequestId))
}