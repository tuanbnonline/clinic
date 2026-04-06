package vn.vietlife.paymentservice.config

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.paymentservice.business.payment.dto.request.invoices.InvoiceRequest
import vn.vietlife.utils.feign.config.FeignInvoiceConfig
import vn.vietlife.utils.feign.dto.request.payment.InvoiceLogPublishResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@FeignClient(
    name = "feeInvoiceClient",
    url = "\${invoice.api.url}",
    configuration = [FeignInvoiceConfig::class]
)
interface FeeInvoiceClient {

    @PostMapping("/invoices")
    fun createInvoice(@RequestBody request: InvoiceRequest)

    @PostMapping("/invoices/{invoiceHeaderId}/publish")
    fun publishInvoice(@PathVariable invoiceHeaderId: UUID): FeignResponse<List<InvoiceLogPublishResponse>>

    @PostMapping("/invoices/{invoiceHeaderId}/pdf")
    fun viewInvoiceHeader(@PathVariable invoiceHeaderId: UUID): ByteArray
}