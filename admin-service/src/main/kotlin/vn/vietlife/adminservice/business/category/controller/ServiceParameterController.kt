package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.ServiceParameterService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-parameters")
class ServiceParameterController(
    private val serviceParameterService: ServiceParameterService
) {
    @GetMapping("/search")
    fun findAllByServiceIdIn(@RequestParam serviceIds: Collection<Long>) =
        BaseResponse(serviceParameterService.findAllByServiceIdIn(serviceIds))
}