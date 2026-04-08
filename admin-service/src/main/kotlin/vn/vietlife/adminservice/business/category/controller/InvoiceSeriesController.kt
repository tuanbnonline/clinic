package vn.vietlife.adminservice.business.category.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesRequest
import vn.vietlife.adminservice.business.category.dto.request.InvoiceSeriesSearchModel
import vn.vietlife.adminservice.business.category.service.impl.InvoiceSeriesService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.core.constant.admin.InvoiceType
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/invoice-series")
class InvoiceSeriesController(
    private val invoiceSeriesService: InvoiceSeriesService
) {

    @PostMapping("create-or-update")
    fun createOrUpdate(
        @RequestBody request: InvoiceSeriesRequest,
    ) = BaseResponse(invoiceSeriesService.createOrUpdate(request))

    @GetMapping("search")
    fun search(
        searchModel: InvoiceSeriesSearchModel,
        pageable: Pageable = Pageable.ofSize(10)
    ) = BaseResponse(invoiceSeriesService.search(searchModel, pageable))

    @GetMapping("get-by-type-and-code")
    fun getByTypeAndCode(
        @RequestParam invoiceType: InvoiceType,
        @RequestParam categoryCode: String,
        @RequestParam groupCategoryCode: String,
    ) = BaseResponse(invoiceSeriesService.getByTypeAndCode(invoiceType, categoryCode, groupCategoryCode))

    @PostMapping("current-no/{symbol}")
    fun updateCurrentNo(
        @PathVariable symbol: String,
    ) = BaseResponse(invoiceSeriesService.updateCurrentNo(symbol))

    @DeleteMapping("delete/{seriesId}")
    fun deleteInvoiceSeries(
        @PathVariable seriesId: UUID,
    ) = BaseResponse(invoiceSeriesService.delete(seriesId))

    @GetMapping("/{seriesId}/details")
    fun getInvoiceDetailById(
        @PathVariable seriesId: UUID,
    ) = BaseResponse(invoiceSeriesService.getDetailById(seriesId))

    @GetMapping("/{symbol}/details-by-symbol")
    fun getInvoiceDetailBySymbol(
        @PathVariable symbol: String,
    ) = BaseResponse(invoiceSeriesService.getDetailBySymbol(symbol))

    @GetMapping("export")
    fun export(searchModel: InvoiceSeriesSearchModel, response: HttpServletResponse) =
        invoiceSeriesService.exportJdbcStreaming(searchModel, response)
}