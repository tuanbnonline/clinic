package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestParam
import vn.vietlife.utils.feign.dto.RefRangeServiceParameterFeignRequest
import vn.vietlife.utils.feign.dto.RefRangeServiceParameterFeignResponse
import vn.vietlife.utils.feign.dto.ServiceAnalyzerRefPatientResponse
import vn.vietlife.utils.feign.dto.response.ServiceParameterFeignResponse
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.UUID

@FeignClient(name = "lis-service")
interface LisClient {
    @GetMapping("/api/v1/service-analyzer-ref-range/{labAnalyzerId}/ref-range")
    fun getAllRefRangePatientByLabAnalyzerIdAndServiceIds(
        @PathVariable labAnalyzerId: UUID,
        @RequestParam sex: String,
        @RequestParam age: Int,
        @RequestParam serviceIds: List<UUID>
    ): FeignResponse<List<ServiceAnalyzerRefPatientResponse>>

    @PostMapping("/api/v1/service-ref-range/service-parameter")
    fun getRefRangeServiceParameter(
        @RequestBody param: RefRangeServiceParameterFeignRequest
    ): FeignResponse<List<RefRangeServiceParameterFeignResponse>>


    @PostMapping("/api/v1/his2lis")
    fun sendHis2Lis(@RequestBody json: String): FeignResponse<Unit>
}