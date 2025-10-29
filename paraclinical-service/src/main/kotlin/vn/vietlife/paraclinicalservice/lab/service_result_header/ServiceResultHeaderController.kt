package vn.vietlife.paraclinicalservice.lab.service_result_header

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/cls-service-result-header")
class ServiceResultHeaderController(val serviceResultHeaderService: ServiceResultHeaderService) {

    @GetMapping("/status")
    fun findServiceResultHeaderStatus() =
        BaseResponse(serviceResultHeaderService.findServiceResultHeaderStatus())
    @GetMapping("/hbu/status")
    fun findHBUServiceResultHeaderStatus() =
        BaseResponse(serviceResultHeaderService.findRoutineServiceResultHeaderStatus())

    @GetMapping("/other/status")
    fun findOtherServiceResultHeaderStatus() =
        BaseResponse(serviceResultHeaderService.findOtherServiceResultHeaderStatus())
}