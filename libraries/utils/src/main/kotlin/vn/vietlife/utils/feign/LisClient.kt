package vn.vietlife.utils.feign

import feign.Headers
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.utils.feign.dto.response.ServiceParameterFeignResponse
import vn.vietlife.utils.payload.FeignResponse

@FeignClient(name = "lis-service")
interface LisClient {
    @GetMapping("/api/v1/service-parameters/search")
    fun getAllServiceParameterByServiceIdIn(
        @RequestParam serviceIds: List<Long>
    ): FeignResponse<List<ServiceParameterFeignResponse>>

    @PostMapping("/api/v1/lis-test-result/his")
    fun sendToLis(@RequestBody json: String)
}