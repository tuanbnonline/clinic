package vn.vietlife.utils.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.utils.feign.dto.request.CreatePatientDTO
import vn.vietlife.utils.feign.dto.request.CustomerFeignRequest
import vn.vietlife.utils.feign.dto.response.PatientFeignResponse
import vn.vietlife.utils.feign.dto.response.PatientResponseDTO
import vn.vietlife.utils.payload.FeignResponse

@FeignClient(name = "outpatient-service")
interface OutpatientClient {

    @PostMapping("/api/v1/patients")
    fun createPatient(@RequestBody entity: CreatePatientDTO): FeignResponse<PatientResponseDTO>


    @GetMapping("/api/v1/patients/{id}")
    fun getById(@PathVariable id: Long): FeignResponse<PatientFeignResponse>

    @PostMapping("api/v1/customers")
    fun createCustomer(@RequestBody request: CustomerFeignRequest): FeignResponse<PatientFeignResponse>
}