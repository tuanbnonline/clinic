package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.utils.feign.config.FeignConfig
import vn.vietlife.utils.feign.dto.ReferenceRangeFeignRequest
import vn.vietlife.utils.feign.dto.ReferenceRangeFeignResponse
import vn.vietlife.utils.feign.dto.response.ServiceParameterFeignResponse
import vn.vietlife.utils.payload.FeignResponse

@FeignClient(name = "lis-service", configuration = [FeignConfig::class])
interface LisClient {
    @GetMapping("/api/v1/service-parameters/search")
    fun getAllServiceParameterByServiceIdIn(
        @RequestParam serviceIds: List<Long>
    ): FeignResponse<List<ServiceParameterFeignResponse>>

    @PostMapping("/api/v1/service-ref-range/reference-range")
    fun findAllServiceRefRangeByServiceParameter(
        @RequestBody param: ReferenceRangeFeignRequest
    ): FeignResponse<List<ReferenceRangeFeignResponse>>


    @PostMapping("/api/v1/his2lis")
    fun sendHis2Lis(@RequestBody json: String): FeignResponse<Unit>
}