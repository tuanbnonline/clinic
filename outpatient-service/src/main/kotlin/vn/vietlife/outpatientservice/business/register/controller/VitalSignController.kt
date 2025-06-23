package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.register.entity.VitalSignEntity
import vn.vietlife.outpatientservice.business.register.service.VitalSignService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/vital-sign")
class VitalSignController(
    private val vitalSignService: VitalSignService,
) {
    @PostMapping("")
    fun saveVitalSign(@RequestBody vitalSign: VitalSignEntity) = BaseResponse(vitalSignService.saveVitalSign(vitalSign))

    @GetMapping("/latest")
    fun getLatestVitalSign(registerId: Long, patientId: Long) =
        BaseResponse(vitalSignService.getLatestVitalSign(registerId, patientId))

    @GetMapping("/by-patient")
    fun getByPatient(patientId: Long) = BaseResponse(vitalSignService.getByPatient(patientId))

    @DeleteMapping("{vitalSignId}")
    fun deleteVitalSign(@PathVariable vitalSignId: Long) = BaseResponse(vitalSignService.deleteVitalSign(vitalSignId))
}