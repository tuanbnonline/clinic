package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.register.entity.VitalSignEntity
import vn.vietlife.outpatientservice.business.register.service.VitalSignService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/vital-sign")
class VitalSignController(
    private val vitalSignService: VitalSignService,
) {
    @PostMapping("")
    fun saveVitalSign(@RequestBody vitalSign: VitalSignEntity) = BaseResponse(vitalSignService.saveVitalSign(vitalSign))

    @GetMapping("/latest")
    fun getLatestVitalSign(registerId: UUID) =
        BaseResponse(vitalSignService.getLatestVitalSign(registerId))

    @GetMapping("/by-patient")
    fun getByPatient(patientId: UUID) = BaseResponse(vitalSignService.getByPatient(patientId))

    @GetMapping("/by-register")
    fun getByRegister(registerId: UUID) = BaseResponse(vitalSignService.findByRegister(registerId))

    @DeleteMapping("{vitalSignId}")
    fun deleteVitalSign(@PathVariable vitalSignId: UUID) = BaseResponse(vitalSignService.deleteVitalSign(vitalSignId))
}