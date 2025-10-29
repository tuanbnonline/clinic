package vn.vietlife.paraclinicalservice.lab.service_result_header

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/cls-service-result-header")
class ServiceResultHeaderController(val labServiceResultHeaderService: LabServiceResultHeaderService) {

    @GetMapping("/status")
    fun findServiceResultHeaderStatus() =
        BaseResponse(labServiceResultHeaderService.findServiceResultHeaderStatus())
    @GetMapping("/hbu/status")
    fun findHBUServiceResultHeaderStatus() =
        BaseResponse(labServiceResultHeaderService.findRoutineServiceResultHeaderStatus())

    @GetMapping("/other/status")
    fun findOtherServiceResultHeaderStatus() =
        BaseResponse(labServiceResultHeaderService.findOtherServiceResultHeaderStatus())
}