package vn.vietlife.lisservice.business.system.ref_range

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/service-ref-range")
class ServiceRefRangerController(
    val serviceRefRangeService: ServiceRefRangeService,
) {

    @GetMapping("/type-data")
    fun findAllDisplayNameTypeData() = BaseResponse(serviceRefRangeService.findAllDisplayNameTypeData())

    @PostMapping("/service-parameter")
    fun getRefRangeServiceParameter(@RequestBody param: RefRangeServiceParameterRequest) =
        BaseResponse(serviceRefRangeService.getRefRangeServiceParameter(param))

    @PostMapping
    fun createOrUpdate(@RequestBody param: LisServiceParameterRequest) {
//        serviceRefRangeService.createOrUpdate(param)
    }
}