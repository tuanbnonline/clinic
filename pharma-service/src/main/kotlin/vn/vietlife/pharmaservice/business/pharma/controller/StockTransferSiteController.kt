package vn.vietlife.pharmaservice.business.pharma.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.pharmaservice.business.constant.ENDPOINT_PREFIX
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite.SearchStockTransferOtherSite
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite.SearchStockTransferSiteRequest
import vn.vietlife.pharmaservice.business.pharma.dto.request.stocktransfersite.StockTransferSiteDetailRequest
import vn.vietlife.pharmaservice.business.pharma.service.StockTransferSiteService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/stock-transfer-site")
class StockTransferSiteController(
    private val stockTransferSiteService: StockTransferSiteService,
) {
    @GetMapping
    fun search(search: SearchStockTransferSiteRequest, pageable: Pageable) =
        BaseResponse(stockTransferSiteService.searchStockTransferSite(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(stockTransferSiteService.getById(id))

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(stockTransferSiteService.getByIdDetail(id))

    @PostMapping
    fun createStockTransferSite(@RequestBody request: StockTransferSiteDetailRequest) =
        BaseResponse(stockTransferSiteService.createStockTransferSite(request))

    @PutMapping("/{id}")
    fun updateStockTransferSite(@PathVariable id: UUID, @RequestBody request: StockTransferSiteDetailRequest) =
        BaseResponse(stockTransferSiteService.updateStockTransferSite(id, request))

    @DeleteMapping("/{id}")
    fun deleteStockTransferSite(@PathVariable id: UUID) = BaseResponse(stockTransferSiteService.delete(id))

    //TODO: check khi có DB trung tâm
    @GetMapping("/other-site")
    fun searchStockTransferOtherSite(search: SearchStockTransferOtherSite, pageable: Pageable) =
        BaseResponse(stockTransferSiteService.searchStockTransferOtherSite(search, pageable))

    @PostMapping("/{id}/confirm")
    fun confirm(@PathVariable id: UUID) =
        BaseResponse(stockTransferSiteService.completed(id))

    @PostMapping("/{id}/cancel")
    fun cancel(@PathVariable id: UUID) =
        BaseResponse(stockTransferSiteService.cancel(id))
}