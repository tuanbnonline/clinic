package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.utils.feign.dto.request.paraclinical.DeletedParaclinicalService
import vn.vietlife.utils.feign.dto.request.paraclinical.PrescribedParaclinicalService
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("/api/v1/service-result-header")
class ServiceResultHeaderController(val labServiceResultHeaderService: LabServiceResultHeaderService) {

    //XN
    @PostMapping("/prescribed-service")
    fun onPrescribedServicePaymentCompleted(@RequestBody prescribedServices: List<PrescribedParaclinicalService>): Any {
        return BaseResponse(labServiceResultHeaderService.onPrescribedServicePaymentCompleted(prescribedServices))
    }


    //XN
    @DeleteMapping("/prescribed-service")
    fun onPrescribedServiceDeleted(@RequestBody deletedParaclinicalService: List<DeletedParaclinicalService>): Any {
        return BaseResponse(labServiceResultHeaderService.onPrescribedServiceDeleted(deletedParaclinicalService))
    }

    @GetMapping("/status")
    fun findServiceResultHeaderStatus() =
        BaseResponse(labServiceResultHeaderService.findServiceResultHeaderStatus())

    @GetMapping("/{resultHeaderId}/attachment")
    fun getAllAttachmentByResultHeaderId(@PathVariable resultHeaderId: UUID) =
        BaseResponse(labServiceResultHeaderService.getAllAttachmentByResultHeaderId(resultHeaderId))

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