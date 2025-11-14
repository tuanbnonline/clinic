package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgRequest
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceOrgSearchRequest
import vn.vietlife.paymentservice.business.payment.service.InvoiceOrgService
import vn.vietlife.utils.payload.BaseResponse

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

}