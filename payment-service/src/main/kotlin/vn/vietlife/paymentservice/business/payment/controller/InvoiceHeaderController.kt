package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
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
}