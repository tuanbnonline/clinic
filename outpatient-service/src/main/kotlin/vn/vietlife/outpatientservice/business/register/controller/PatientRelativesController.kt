package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.register.service.PatientRelativesService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/relative-patients")
class PatientRelativesController(
    private val patientRelativesService: PatientRelativesService
) {
    @GetMapping
    fun getPatientRelatives(@RequestParam patientId: Long): BaseResponse {
        return BaseResponse(patientRelativesService.findAllByPatientId(patientId))
    }

    @GetMapping("/get-by-relation-and-patient")
    fun getPatientRelativeByPatientIdAndRelation(
        @RequestParam patientId: Long,
        @RequestParam relationId: Long
    ): BaseResponse {
        return BaseResponse(patientRelativesService.findByRelationIdAndPatientId(patientId, relationId))
    }


}