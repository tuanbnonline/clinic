package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.utils.feign.dto.request.paraclinical.ParaclinicalPrescribedService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-result-header")
class ServiceResultHeaderController(val labServiceResultHeaderService: LabServiceResultHeaderService) {

    //XN
    @PostMapping("/prescribed-service/on-payment-completed")
    fun onPrescribedServicePaymentCompleted(@RequestBody prescribedServices: List<ParaclinicalPrescribedService>): Any {
        return BaseResponse(labServiceResultHeaderService.onPrescribedServicePaymentCompleted(prescribedServices))
    }

    @GetMapping("/status")
    fun findServiceResultHeaderStatus() =
        BaseResponse(labServiceResultHeaderService.findServiceResultHeaderStatus())

    @GetMapping("/hbu/status")
    fun findHBUServiceResultHeaderStatus() =
        BaseResponse(labServiceResultHeaderService.findRoutineServiceResultHeaderStatus())

    @GetMapping("/other/status")
    fun findOtherServiceResultHeaderStatus() =
        BaseResponse(labServiceResultHeaderService.findOtherServiceResultHeaderStatus())

    @GetMapping("/out/status")
    fun findOutServiceResultHeaderStatus() =
        BaseResponse(labServiceResultHeaderService.findOutServiceResultHeaderStatus())

}