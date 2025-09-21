package vn.vietlife.outpatientservice.business.cls

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/cls-service-result-header")
class ClsServiceResultHeaderController(val clsServiceResultHeaderService: ClsServiceResultHeaderService) {

    @GetMapping("/status")
    fun findServiceResultHeaderStatus() =
        BaseResponse(clsServiceResultHeaderService.findServiceResultHeaderStatus())
    @GetMapping("/hbu/status")
    fun findHBUServiceResultHeaderStatus() =
        BaseResponse(clsServiceResultHeaderService.findHBUServiceResultHeaderStatus())

    @GetMapping("/other/status")
    fun findOtherServiceResultHeaderStatus() =
        BaseResponse(clsServiceResultHeaderService.findOtherServiceResultHeaderStatus())
}