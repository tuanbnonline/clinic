package vn.vietlife.lisservice.business.system.service_parameter

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.lisservice.business.system.ref_range.LisServiceParameterRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-parameter")
class LisServiceParameterController(
    val lisServiceParameterService: LisServiceParameterService,
) {

    @GetMapping
    fun findAllByServiceId(serviceId: UUID, pageable: Pageable) =
        BaseResponse(lisServiceParameterService.findAllByServiceIdOrderByOrderNumLastNull(serviceId, pageable))

    @PostMapping
    fun createOrUpdate(@RequestBody param: LisServiceParameterRequest) =
        BaseResponse(lisServiceParameterService.createOrUpdate(param))

    @DeleteMapping
    fun softDeleteByServiceIdAndParameterId(serviceId: UUID, parameterId: UUID) =
        BaseResponse(lisServiceParameterService.softDeleteByServiceIdAndParameterId(serviceId, parameterId))
}