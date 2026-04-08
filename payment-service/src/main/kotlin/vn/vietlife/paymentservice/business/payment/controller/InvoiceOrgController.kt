package vn.vietlife.paymentservice.business.payment.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgRequest
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgSearchRequest
import vn.vietlife.paymentservice.business.payment.service.InvoiceOrgService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/invoice-org")
class InvoiceOrgController(
    private val invoiceOrgService: InvoiceOrgService
) {
    @GetMapping("")
    fun getAll() = BaseResponse(
        invoiceOrgService.getAll()
    )

    @PostMapping("")
    fun createOrUpdate(@RequestBody request: InvoiceOrgRequest) = BaseResponse(
        invoiceOrgService.createOrUpdate(request)
    )

    @GetMapping("search")
    fun search(searchModel: InvoiceOrgSearchRequest, pageable: Pageable) = BaseResponse(
        invoiceOrgService.search(searchModel, pageable)
    )

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(invoiceOrgService.getById(id))

    @GetMapping("detail/{symbol}")
    fun getDetailByInvoiceSeriesSymbol(@PathVariable symbol: String) = BaseResponse(invoiceOrgService.getDetailByInvoiceSeriesSymbol(symbol))


    @DeleteMapping("/{id}/deleted")
    fun deletedById(@PathVariable id: UUID) = BaseResponse(invoiceOrgService.deletedById(id))

    @GetMapping("export")
    fun export(searchModel: InvoiceOrgSearchRequest, response: HttpServletResponse) =
        invoiceOrgService.exportJdbcStreaming(searchModel, response)

}