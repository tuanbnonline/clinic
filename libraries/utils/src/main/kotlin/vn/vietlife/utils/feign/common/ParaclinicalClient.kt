package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.utils.feign.dto.request.paraclinical.ClsMaterialUsedFeignRequest
import vn.vietlife.utils.feign.dto.request.paraclinical.DeletedParaclinicalService
import vn.vietlife.utils.feign.dto.request.paraclinical.PrescribedParaclinicalService
import vn.vietlife.utils.payload.FeignResponse

@FeignClient(name = "paraclinical-service")
interface ParaclinicalClient {
    @PostMapping("/api/v1/service-result-header/prescribed-service")
    fun pushPrescribedService(@RequestBody prescribedServiceIds: List<PrescribedParaclinicalService>): FeignResponse<Unit>

    @DeleteMapping("/api/v1/service-result-header/prescribed-service")
    fun deletePrescribedService(@RequestBody prescribedServiceIds: List<DeletedParaclinicalService>): FeignResponse<Unit>

    @PostMapping("/api/v1/lab-lis/routine/test-result")
    fun sendLisTestResult2His(@RequestBody json: String): FeignResponse<Unit>

    @PostMapping("/api/v1/cls-materials-used/create-by-register-service")
    fun createByClsMaterialsUsedRegisterService(@RequestBody request: ClsMaterialUsedFeignRequest): FeignResponse<Any>
}