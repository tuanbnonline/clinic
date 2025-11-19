package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceHeaderSearchModel
import vn.vietlife.paymentservice.business.payment.service.InvoiceHeaderService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/invoice-header")
class InvoiceHeaderController(
    private val invoiceHeaderService: InvoiceHeaderService
) {

    @GetMapping("search")
    fun search(
        search: InvoiceHeaderSearchModel, pageable: Pageable
    ) = BaseResponse(invoiceHeaderService.search(search, pageable))
}