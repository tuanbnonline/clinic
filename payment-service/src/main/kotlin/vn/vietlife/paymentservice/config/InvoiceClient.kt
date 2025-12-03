package vn.vietlife.paymentservice.config

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequest
import vn.vietlife.paymentservice.business.payment.dto.response.InvoiceLogPublishResponse
import java.util.*

@FeignClient(
    name = "invoiceClient",
    url = "\${invoice.api.url}",
    configuration = [FeignInvoiceConfig::class]
)
interface InvoiceClient {

    @PostMapping("/invoices")
    fun createInvoice(@RequestBody request: InvoiceRequest)

    @PostMapping("/invoices/{invoiceHeaderId}/publish")
    fun publishInvoice(@PathVariable invoiceHeaderId: UUID): InvoiceLogPublishResponse
}