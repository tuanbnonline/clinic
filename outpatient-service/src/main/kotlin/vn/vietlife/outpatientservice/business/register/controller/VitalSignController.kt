package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
    fun getLatestVitalSign(registerId: UUID, patientId: UUID) =
        BaseResponse(vitalSignService.getLatestVitalSign(registerId, patientId))

    @GetMapping("/by-patient")
    fun getByPatient(patientId: UUID) = BaseResponse(vitalSignService.getByPatient(patientId))

    @DeleteMapping("{vitalSignId}")
    fun deleteVitalSign(@PathVariable vitalSignId: UUID) = BaseResponse(vitalSignService.deleteVitalSign(vitalSignId))
}