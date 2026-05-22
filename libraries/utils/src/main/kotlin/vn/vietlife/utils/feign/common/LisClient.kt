package vn.vietlife.utils.feign.common

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.feign.dto.AbnormalFlagTestResultFeignResponse
import vn.vietlife.utils.feign.dto.PatientTestResultFeignRequest
import vn.vietlife.utils.feign.dto.ServiceAnalyzerRefPatientResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@FeignClient(name = "lis-service")
interface LisClient {
    @GetMapping("/api/v1/service-analyzer-ref-range/{labAnalyzerId}/ref-range")
    fun getAllRefRangePatientByLabAnalyzerIdAndServiceIds(
        @PathVariable labAnalyzerId: UUID,
        @RequestParam sex: String,
        @RequestParam age: Int,
        @RequestParam serviceIds: Collection<UUID>
    ): FeignResponse<List<ServiceAnalyzerRefPatientResponse>>

    @PostMapping("/api/v1/service-analyzer-ref-range/abnormal")
    fun getRefRangeServiceParameter(
        @RequestBody param: PatientTestResultFeignRequest
    ): FeignResponse<List<AbnormalFlagTestResultFeignResponse>>


    @PostMapping("/api/v1/his2lis")
    fun sendHis2Lis(@RequestBody json: String): FeignResponse<Unit>

    @PostMapping("/api/v1/lab-analyzer-configs")
    fun createLabConfig(@RequestBody param: Map<String, Any?>): FeignResponse<Unit>

    @PostMapping("/api/v1/lab-analyzer-configs/{id}")
    fun createLabConfig(@PathVariable id: UUID): FeignResponse<Unit>

    @GetMapping("/api/v1/lab-analyzer-configs/machine/{machineId}/exist")
    fun configExistByMachineId(@PathVariable machineId: UUID): FeignResponse<Boolean>
}