package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.utils.feign.dto.request.paraclinical.ParaclinicalPrescribedService
import vn.vietlife.utils.payload.FeignResponse

@FeignClient(name = "paraclinical-service")
interface ParaclinicalClient {
    @PostMapping("/api/v1/prescribed-service/on-payment-completed")
    fun sendPrescribedServicePaymentCompleted(@RequestBody prescribedServiceIds: List<ParaclinicalPrescribedService>): FeignResponse<Unit>
}