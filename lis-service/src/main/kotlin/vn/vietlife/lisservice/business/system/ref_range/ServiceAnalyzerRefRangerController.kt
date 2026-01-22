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
    fun getAllByServiceId(
        @PathVariable serviceId: UUID,
        @RequestParam(required = false) labAnalyzerIds: List<UUID>? = listOf(),
        pageable: Pageable
    ) =
        BaseResponse(serviceAnalyzerRefRangeService.getAllByServiceId(serviceId, labAnalyzerIds!!, pageable))

    @GetMapping("/{serviceId}/analyzer")
    fun getAllAnalyzerByServiceId(@PathVariable serviceId: UUID, pageable: Pageable) =
        BaseResponse(serviceAnalyzerRefRangeService.getAllAnalyzerByServiceId(serviceId, pageable))

    @PostMapping("/abnormal")
    fun getRefRangeServiceParameter(@RequestBody param: PatientTestResultRequest) =
        BaseResponse(serviceAnalyzerRefRangeService.getRefRangeServiceParameter(param))

    @PostMapping
    fun createOrUpdate(@RequestBody param: ServiceParameterAnalyzerRefRequest) =
        BaseResponse(serviceAnalyzerRefRangeService.createOrUpdate(param))

    @DeleteMapping("/{serviceAnalyzerRefId}")
    fun softDeleteByServiceAnalyzerRefId(@PathVariable serviceAnalyzerRefId: UUID) =
        BaseResponse(serviceAnalyzerRefRangeService.softDeleteByServiceAnalyzerRefId(serviceAnalyzerRefId))

}