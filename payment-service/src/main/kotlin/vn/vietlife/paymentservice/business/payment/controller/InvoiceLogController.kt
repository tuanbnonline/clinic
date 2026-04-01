package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.service.InvoiceLogService
import vn.vietlife.utils.feign.dto.request.payment.InvoiceLogPublishResponse
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/invoice-log")
class InvoiceLogController(
    private val invoiceLogService: InvoiceLogService,
) {

    @PostMapping("{invoiceHeaderId}")
    fun createOrUpdate(@PathVariable invoiceHeaderId: UUID, @RequestBody invoiceLogPublishes: List<InvoiceLogPublishResponse>) = BaseResponse(
        invoiceLogService.create(invoiceHeaderId, invoiceLogPublishes)
    )
}