package vn.vietlife.lisservice.business.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.lisservice.business.dto.ParameterHostCodeRequest
import vn.vietlife.lisservice.business.dto.PatientTestResultRequest
import vn.vietlife.lisservice.business.dto.ServiceParameterAnalyzerRefRequest
import vn.vietlife.lisservice.business.service.ServiceAnalyzerRefRangeService
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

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

    @GetMapping("/{labAnalyzerId}/ref-range")
    fun getAllRefRangePatientByLabAnalyzerIdAndServiceIdIn(
        @PathVariable labAnalyzerId: UUID,
        @RequestParam sex: String,
        @RequestParam age: Int,
        @RequestParam serviceIds: List<UUID>
    ) = BaseResponse(
        serviceAnalyzerRefRangeService.getAllRefRangePatientByLabAnalyzerIdAndServiceIdIn(
            sex,
            age,
            labAnalyzerId,
            serviceIds
        )
    )

    @GetMapping("/{serviceId}/analyzer/{labAnalyzerId}/host-code")
    fun findAllHostCodeByServiceIdAndLabAnalyzerId(
        @PathVariable serviceId: UUID,
        @PathVariable labAnalyzerId: UUID,
        pageable: Pageable
    ) =
        BaseResponse(
            serviceAnalyzerRefRangeService.getAllHostCodeByServiceIdAndLabAnalyzerId(
                serviceId,
                labAnalyzerId,
                pageable
            )
        )


    @GetMapping("/{serviceId}/analyzer")
    fun getAllAnalyzerByServiceId(@PathVariable serviceId: UUID, pageable: Pageable) =
        BaseResponse(serviceAnalyzerRefRangeService.getAllAnalyzerByServiceId(serviceId, pageable))

    @GetMapping("/analyzer")
    fun getAllAnalyzerByServiceIdIn(@RequestParam serviceIds: List<UUID>, pageable: Pageable) =
        BaseResponse(serviceAnalyzerRefRangeService.getAllAnalyzerByServiceIdIn(serviceIds, pageable))

    @PostMapping("/abnormal")
    fun getRefRangeServiceParameter(@RequestBody param: PatientTestResultRequest) =
        BaseResponse(serviceAnalyzerRefRangeService.getAbnormalFlagServiceParameter(param))

    @PostMapping
    fun createOrUpdate(@RequestBody param: ServiceParameterAnalyzerRefRequest) =
        BaseResponse(serviceAnalyzerRefRangeService.createOrUpdate(param))

    @PutMapping("/host-code")
    fun updateHostCode(@RequestBody param: List<ParameterHostCodeRequest>) =
        BaseResponse(serviceAnalyzerRefRangeService.updateHostCode(param))

    @DeleteMapping("/{serviceAnalyzerRefId}")
    fun softDeleteByServiceAnalyzerRefId(@PathVariable serviceAnalyzerRefId: UUID) =
        BaseResponse(serviceAnalyzerRefRangeService.softDeleteByServiceAnalyzerRefId(serviceAnalyzerRefId))

}