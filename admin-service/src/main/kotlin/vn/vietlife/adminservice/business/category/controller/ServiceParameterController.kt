package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.ClsServiceParameterService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-parameters")
class ServiceParameterController(
    private val clsServiceParameterService: ClsServiceParameterService
) {
    @GetMapping("/search")
    fun findAllByServiceIdIn(@RequestParam serviceIds: Collection<UUID>) =
        BaseResponse(clsServiceParameterService.findAllByServiceIdIn(serviceIds))
}