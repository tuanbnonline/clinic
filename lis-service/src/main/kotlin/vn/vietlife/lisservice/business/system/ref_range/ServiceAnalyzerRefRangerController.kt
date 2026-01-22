package vn.vietlife.lisservice.business.system.ref_range

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-analyzer-ref-range")
class ServiceAnalyzerRefRangerController(
    val serviceAnalyzerRefRangeService: ServiceAnalyzerRefRangeService,
) {

    @GetMapping("/{serviceId}")
    fun findAllByServiceIdAndSiteId(serviceId: UUID, pageable: Pageable) =
        BaseResponse(serviceAnalyzerRefRangeService.findAllByServiceId(serviceId, pageable))

    @GetMapping("/{serviceId}/analyzer")
    fun findAllAnalyzerByServiceId(@PathVariable serviceId: UUID) =
        BaseResponse(serviceAnalyzerRefRangeService.findAllAnalyzerByServiceId(serviceId))

    @GetMapping("/type-data")
    fun findAllDisplayNameTypeData() = BaseResponse(serviceAnalyzerRefRangeService.findAllDisplayNameTypeData())

    @PostMapping("/service-parameter")
    fun getRefRangeServiceParameter(@RequestBody param: PatientTestResultRequest) =
        BaseResponse(serviceAnalyzerRefRangeService.getRefRangeServiceParameter(param))

    @PostMapping
    fun createOrUpdate(@RequestBody param: ServiceParameterAnalyzerRefRequest) =
        BaseResponse(serviceAnalyzerRefRangeService.createOrUpdate(param))

}