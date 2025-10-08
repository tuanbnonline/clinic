package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.register.service.PatientInsuranceService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/patient-insurance")
class PatientInsuranceController(
    private val patientInsuranceService: PatientInsuranceService,
) {
    @GetMapping("/by-patient-id/{patientId}")
    fun findAllByPatientId(@PathVariable patientId: UUID): BaseResponse =
        BaseResponse(patientInsuranceService.getInsuranceByPatientId(patientId))
}