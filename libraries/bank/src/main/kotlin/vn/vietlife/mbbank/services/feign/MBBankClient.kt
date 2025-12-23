package vn.vietlife.mbbank.services.feign

import org.springframework.cloud.openfeign.FeignClient

@FeignClient(
    name = "invoiceClient",
    url = "\${invoice.api.url:}",
)
interface MBBankClient {
}