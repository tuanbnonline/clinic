package vn.vietlife.paraclinicalservice.lab.lab_lis

import org.springframework.context.ApplicationEventPublisher
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.constant.ENDPOINT_PREFIX
import vn.vietlife.paraclinicalservice.lab.event.Lis2LabTestResultEvent
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/lab-lis")
class LabLisController(
    private val eventPublisher: ApplicationEventPublisher
) {

    @PostMapping("/routine/test-result")
    fun lisHbuTestResult2Cls(@RequestBody json: String): Any {
        eventPublisher.publishEvent(Lis2LabTestResultEvent(json))
        return BaseResponse<Unit>()
    }
}