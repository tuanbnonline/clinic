package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.register.dto.request.IsSamePatientRequest
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.entity.PatientEntity
import vn.vietlife.outpatientservice.business.register.service.PatientService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/patients")
class PatientController(
    val patientService: PatientService,
) {

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(patientService.findById(id))

    @PostMapping
    fun createPatient(@RequestBody entity: PatientEntity) = BaseResponse(patientService.createPatient(entity))

    @GetMapping
    fun searchPatient(search: PatientSearchRequestDTO, pageable: Pageable) =
        BaseResponse(patientService.search(search, pageable))

    @GetMapping("name-pid")
    fun searchNamePid(keyword: String, pageable: Pageable) =
        BaseResponse(patientService.searchNameOrPid(keyword, pageable))

    @GetMapping("is-same-patient")
    fun isSamePatient(request: IsSamePatientRequest) = BaseResponse(patientService.isSamePatient(request))
}