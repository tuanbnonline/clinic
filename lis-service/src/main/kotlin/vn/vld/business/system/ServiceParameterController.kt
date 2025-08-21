package vn.vld.business.system

import org.springframework.stereotype.Controller
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import vn.vld.business.system.ref_range.ServiceRefRangeService
import vn.vld.business.system.ref_range.CreateOrUpdateServiceParameter
import vn.vld.business.system.ref_range.ServiceParameterRequest

@Controller
@RequestMapping("/api/v1/lis/service-parameter")
class ServiceParameterController(
    val serviceParameterService: ServiceParameterService,
) {


    @GetMapping
    fun search(): List<ServiceParameterRequest>? {
        return null
    }

    @PostMapping
    fun createOrUpdate(param: List<CreateOrUpdateServiceParameter>) {
        serviceParameterService.createOrUpdate(param)
    }
}