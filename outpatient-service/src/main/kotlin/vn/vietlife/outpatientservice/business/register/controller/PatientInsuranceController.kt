package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.register.service.PatientInsuranceService
import vn.vietlife.utils.payload.BaseResponse
import vn.vietlife.utils.payload.FeignResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/patient-insurance")
class PatientInsuranceController(
    private val patientInsuranceService: PatientInsuranceService,
) {
    @GetMapping("/by-patient-id/{patientId}")
    fun findAllByPatientId(@PathVariable patientId: UUID) =
        BaseResponse(patientInsuranceService.getInsuranceByPatientId(patientId))

    @PutMapping("update-paid")
    fun updatePatientInsurance(@RequestParam patientId: UUID?, @RequestParam registerId: UUID?) =
        BaseResponse(patientInsuranceService.updatePaidByPatientIdAndRegisterId(patientId, registerId))
}