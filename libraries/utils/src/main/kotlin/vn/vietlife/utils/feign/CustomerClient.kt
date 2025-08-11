package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.utils.feign.dto.response.feign.VoucherSerialFeignResponse
import java.util.*

@FeignClient(name = "customer-service")
interface CustomerClient {

    @PutMapping("/api/v1/voucher-serials/update")
    fun updateVoucherSerial(@RequestBody requestDTO: VoucherSerialFeignResponse): ResponseEntity<Void>

    @PutMapping("/api/v1/service-customer-combos/payment-status")
    fun updateServiceComboCustomer(
        @RequestParam serviceComboCustomerId: UUID?
    ): ResponseEntity<Void>

    @PostMapping("/api/v1/appointments/{{id}}/assign-register-and-complete")
    fun assignRegisterToAppointmentAndComplete(
        @PathVariable id: UUID, @RequestParam registerId: UUID
    ): ResponseEntity<Unit>

}