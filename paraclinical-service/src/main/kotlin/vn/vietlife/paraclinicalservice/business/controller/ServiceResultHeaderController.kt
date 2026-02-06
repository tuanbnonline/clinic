package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.business.service.LabServiceResultHeaderService
import vn.vietlife.paraclinicalservice.lab.event.LabPrescribedService
import vn.vietlife.utils.feign.dto.request.paraclinical.DeletedServiceFeignRequest
import vn.vietlife.utils.feign.dto.request.paraclinical.PrescribedServiceFeignRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("/api/v1/service-result-header")
class ServiceResultHeaderController(val labServiceResultHeaderService: LabServiceResultHeaderService) {

    //XN
    @PostMapping("/prescribed-service")
    fun onServicePrescribed(@RequestBody prescribedServices: List<LabPrescribedService>): Any {
        return BaseResponse(labServiceResultHeaderService.onServicePrescribed(prescribedServices))
    }


    //XN
    @DeleteMapping("/prescribed-service")
    fun onPrescribedServiceDeleted(@RequestBody deletedParaclinicalService: List<DeletedServiceFeignRequest>): Any {
        return BaseResponse(labServiceResultHeaderService.onPrescribedServiceDeleted(deletedParaclinicalService))
    }

    @GetMapping("/{resultHeaderId}/attachment")
    fun getAllAttachmentByResultHeaderId(@PathVariable resultHeaderId: UUID) =
        BaseResponse(labServiceResultHeaderService.getAllAttachmentByResultHeaderId(resultHeaderId))

}