package vn.vietlife.business.system.service_parameter

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.business.system.ref_range.LisServiceParameterRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-parameter")
class LisServiceParameterController(
    val lisServiceParameterService: LisServiceParameterService,
) {

    @GetMapping
    fun findAllByServiceId(serviceId: UUID, pageable: Pageable): Any? {
        return BaseResponse(lisServiceParameterService.findAllByServiceId(serviceId, pageable))
    }

    @PostMapping
    fun createOrUpdate(@RequestBody param: LisServiceParameterRequest): Any {
        return BaseResponse(lisServiceParameterService.createOrUpdate(param))
    }

    @DeleteMapping
    fun softDeleteByServiceIdAndParameterId(serviceId: UUID, parameterId: UUID): Any {
        return BaseResponse(lisServiceParameterService.softDeleteByServiceIdAndParameterId(serviceId, parameterId))
    }
}