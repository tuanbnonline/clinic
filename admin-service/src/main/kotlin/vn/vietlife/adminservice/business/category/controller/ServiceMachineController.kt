package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.ServiceMachineService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-machine")
class ServiceMachineController(
    private val serviceMachineService: ServiceMachineService
) {

    @GetMapping("/get-machine-group-code")
    fun getMachineGroupCodeByServiceId(@RequestParam serviceId: UUID) = BaseResponse(serviceMachineService.getMachineGroupCodeByServiceId(serviceId))
}