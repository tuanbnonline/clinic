package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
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

    @GetMapping("/api/v1/order/order-detail/")
    fun createOrderAndService(@RequestBody dto: Map<String, Any>): FeignResponse<Any>

    @GetMapping("/api/v1/specimen/specimen-test/")
    fun createSpecimenAndSpecimenTest(dto: Map<String, Any>): FeignResponse<Any>
}