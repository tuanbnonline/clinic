package vn.vld.business.system

import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/service-parameters")
class ServiceParameterController(
    private val lisServiceParameterService: ClsServiceParameterService
) {
//
//    @GetMapping("/search")
//    fun findAllByServiceIdIn(@RequestParam serviceIds: Collection<Long>) =
//        BaseResponse(lisServiceParameterService.findAllByServiceIdIn(serviceIds))
}