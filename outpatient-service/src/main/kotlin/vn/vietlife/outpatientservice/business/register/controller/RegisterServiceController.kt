package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.register.dto.request.PrescribedService
import vn.vietlife.outpatientservice.business.register.entity.RegisterServiceEntity
import vn.vietlife.outpatientservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/register-service")
class RegisterServiceController(
    private val registerServiceService: RegisterServiceService
) {

    @GetMapping("/{id}")
    fun findRegisterServiceById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(registerServiceService.findById(id))
    }

    @PutMapping("update-list-register-service")
    fun updateLstRegisterService(
        @RequestBody lstRegisterService: List<RegisterServiceEntity>
    ): BaseResponse {
        return BaseResponse(registerServiceService.updateLstRegisterService(lstRegisterService))
    }

    @GetMapping("/waiting-patient")
    fun getWaitingPatientService(@RequestParam serviceId: Long): BaseResponse {
        return BaseResponse(registerServiceService.getWaitingPatientService(serviceId))
    }

    @GetMapping("/{registerId}/prescribed")
    fun getStandalonePrescribedServices(@PathVariable registerId: Long) =
        BaseResponse(registerServiceService.getPrescribedServices(registerId))

    @PostMapping("/{registerId}/prescribed")
    fun savePrescribedServices(
        @PathVariable registerId: Long,
        @RequestBody prescribedServices: List<PrescribedService>
    ) = BaseResponse(registerServiceService.savePrescribedServices(registerId, prescribedServices))
}