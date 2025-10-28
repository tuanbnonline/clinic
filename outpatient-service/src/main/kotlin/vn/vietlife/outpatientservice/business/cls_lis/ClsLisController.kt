package vn.vietlife.outpatientservice.business.cls_lis

import org.springframework.context.ApplicationEventPublisher
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.outpatientservice.business.event.Lis2ClsTestResultEvent
import vn.vietlife.outpatientservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/cls-lis")
class ClsLisController(
    private val clsLisService: ClsLisService,
    private val eventPublisher: ApplicationEventPublisher
) {

    @PostMapping("/hbu/test-result")
    fun lisHbuTestResult2Cls(@RequestBody json: String): Any {
        eventPublisher.publishEvent(Lis2ClsTestResultEvent(json))
        return BaseResponse<Any>()
    }
}