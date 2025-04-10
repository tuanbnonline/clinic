package vn.vietlife.registerservice.business.register.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.registerservice.business.register.service.PatientService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/patients")
class PatientController(
    val patientService: PatientService,
) {

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(patientService.findById(id))
    }
}