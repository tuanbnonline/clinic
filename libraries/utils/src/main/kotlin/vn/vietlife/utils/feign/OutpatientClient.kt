package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import vn.vietlife.utils.feign.config.FeignConfig
import vn.vietlife.utils.feign.dto.request.CreatePatientDTO
import vn.vietlife.utils.feign.dto.request.outpatient.CustomerFeignRequest
import vn.vietlife.utils.feign.dto.response.ExamResponse
import vn.vietlife.utils.feign.dto.response.PatientFeignResponse
import vn.vietlife.utils.feign.dto.response.PatientResponseDTO
import vn.vietlife.utils.feign.dto.response.ServiceCustomerComboFeignResponse
import vn.vietlife.utils.feign.dto.response.feign.RegisterServiceFeignResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@FeignClient(name = "outpatient-service", configuration = [FeignConfig::class])
interface OutpatientClient {

    @PostMapping("/api/v1/patients")
    fun createPatient(@RequestBody entity: CreatePatientDTO): FeignResponse<PatientResponseDTO>


    @GetMapping("/api/v1/patients/{id}")
    fun getById(@PathVariable id: UUID): FeignResponse<PatientFeignResponse>

    @PostMapping("api/v1/customers")
    fun createCustomer(
        @RequestHeader headers: Map<String, Any?>,
        @RequestBody request: CustomerFeignRequest,
    ): FeignResponse<PatientFeignResponse>

    @GetMapping("/api/v1/register-service/{id}")
    fun findRegisterServiceById(@PathVariable id: UUID?): FeignResponse<RegisterServiceFeignResponse>

    @PutMapping("/api/v1/register-service/update-list-register-service")
    fun updateLstRegisterService(@RequestBody lstRequestDTO: List<RegisterServiceFeignResponse>): ResponseEntity<Void>

    @GetMapping("/api/v1/service-customer-combos/{id}")
    fun findServiceCustomerComboById(@PathVariable id: UUID?): FeignResponse<ServiceCustomerComboFeignResponse>

    @GetMapping("/api/v1/exam/{id}")
    fun getByExamId(@PathVariable id: UUID?): FeignResponse<ExamResponse>

    @PostMapping("/api/v1/exam/insert-after-payment")
    fun insertExam(@RequestBody lstRegisterServiceId: MutableList<UUID>): ResponseEntity<Void>

    @PostMapping("/api/v1/cls-lis/hbu/test-result")
    fun sendLisTestResult2His(@RequestBody json: String): FeignResponse<Unit>

}