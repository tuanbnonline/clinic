package vn.vietlife.pharmaservice.business.pharma.feign

import org.springframework.cloud.openfeign.FeignClient
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import vn.vietlife.pharmaservice.business.pharma.dto.request.CreatePatientDTO
import vn.vietlife.pharmaservice.business.pharma.dto.response.PatientResponseDTO
import vn.vietlife.utils.payload.FeignResponse

@FeignClient(name = "outpatient-service")
interface OutpatientClient {

    @PostMapping("/api/v1/patients")
    fun createPatient(@RequestBody entity: CreatePatientDTO): FeignResponse<PatientResponseDTO>

}