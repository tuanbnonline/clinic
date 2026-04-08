package vn.vietlife.utils.feign.invoice

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.utils.feign.config.FeignInvoiceConfig
import vn.vietlife.utils.feign.dto.request.payment.InvoiceFeignRequest
import vn.vietlife.utils.feign.dto.request.payment.InvoiceLogPublishResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@FeignClient(
    name = "invoiceClient",
    url = "\${invoice.api.url:}",
    configuration = [FeignInvoiceConfig::class]
)
interface InvoiceClient {

    @PostMapping("/invoices")
    fun createInvoice(@RequestBody request: InvoiceFeignRequest)

    @PostMapping("/invoices/{invoiceHeaderId}/publish")
    fun publishInvoice(@PathVariable invoiceHeaderId: UUID): FeignResponse<List<InvoiceLogPublishResponse>>
}