package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.utils.feign.dto.response.feign.VoucherSerialFeignResponse

@FeignClient(name = "customer-service")
interface CustomerClient {

    @PutMapping("/api/v1/voucher-serials/update")
    fun updateVoucherSerial(@RequestBody requestDTO: VoucherSerialFeignResponse): ResponseEntity<Void>

    @PutMapping("/api/v1/service-customer-combos/payment-status")
    fun updateServiceComboCustomer(
        @RequestParam serviceCustomerId: Long?,
        @RequestParam isPartially: Boolean?
    ): ResponseEntity<Void>

}