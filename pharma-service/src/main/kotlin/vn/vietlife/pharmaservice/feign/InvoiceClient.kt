package vn.vietlife.pharmaservice.feign

import org.springframework.cloud.openfeign.FeignClient

@FeignClient(
    name = "invoiceClient",
    url = "\${invoice.api.url}",
    configuration = [FeignInvoiceConfig::class]
)
interface InvoiceClient {

//    @PostMapping("/invoices")
//    fun createInvoice(@RequestBody request: InvoiceRequest)
//
//    @PostMapping("/invoices/{invoiceHeaderId}/publish")
//    fun publishInvoice(@PathVariable invoiceHeaderId: UUID): InvoiceLogPublishResponse
}