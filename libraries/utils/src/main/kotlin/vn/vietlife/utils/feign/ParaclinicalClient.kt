package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.utils.feign.dto.request.paraclinical.ClsMaterialUsedFeignRequest
import vn.vietlife.utils.feign.dto.request.paraclinical.ParaclinicalPrescribedService
import vn.vietlife.utils.payload.FeignResponse

@FeignClient(name = "paraclinical-service")
interface ParaclinicalClient {
    @PostMapping("/api/v1/service-result-header/prescribed-service/on-payment-completed")
    fun sendPrescribedServicePaymentCompleted(@RequestBody prescribedServiceIds: List<ParaclinicalPrescribedService>): FeignResponse<Unit>

    @PostMapping("/api/v1/lab-lis/routine/test-result")
    fun sendLisTestResult2His(@RequestBody json: String): FeignResponse<Unit>

    @PostMapping("/api/v1/cls-materials-used/create-by-register-service")
    fun createByClsMaterialsUsedRegisterService(@RequestBody request: ClsMaterialUsedFeignRequest): FeignResponse<Any>
}