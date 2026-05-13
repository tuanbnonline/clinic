package vn.vietlife.paymentservice.business.payment.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceHeaderSearchModel
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequestModel
import vn.vietlife.paymentservice.business.payment.service.InvoiceHeaderService
import vn.vietlife.utils.feign.dto.request.payment.feepharma.FeePharmaInvoicerHeaderRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/invoice-header")
class InvoiceHeaderController(
    private val invoiceHeaderService: InvoiceHeaderService
) {

    @GetMapping("search")
    fun search(
        search: InvoiceHeaderSearchModel, pageable: Pageable
    ) = BaseResponse(invoiceHeaderService.search(search, pageable))

    @PostMapping("")
    fun createOrUpdate(@RequestBody request: InvoiceRequestModel) = BaseResponse(
        invoiceHeaderService.createOrUpdate(request)
    )

    @PostMapping("save-from-fee-pharma")
    fun saveFromFeePharma(@RequestBody request: FeePharmaInvoicerHeaderRequest) = BaseResponse(
        invoiceHeaderService.saveFromFeePharma(request)
    )

    @GetMapping("info-buyer/{patientId}")
    fun getInfoBuyer(
        @PathVariable patientId: UUID
    ) = BaseResponse(invoiceHeaderService.getInfoBuyerByPatientId(patientId))

    @PostMapping("print/{invoiceHeaderId}")
    fun printInvoiceHeader(
        @PathVariable invoiceHeaderId: UUID
    ): ResponseEntity<ByteArray> {
        val pdfBytes = invoiceHeaderService.printInvoice(invoiceHeaderId)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=invoice.pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdfBytes)
    }

    @GetMapping("export")
    fun export(searchModel: InvoiceHeaderSearchModel, response: HttpServletResponse) =
        invoiceHeaderService.exportJdbcStreaming(searchModel, response)

    @GetMapping("detail/{invoiceHeaderId}")
    fun getDetail(
        @PathVariable invoiceHeaderId: UUID
    ) = BaseResponse(invoiceHeaderService.getDetail(invoiceHeaderId))
}