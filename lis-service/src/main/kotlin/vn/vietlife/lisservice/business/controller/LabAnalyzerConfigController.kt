package vn.vietlife.lisservice.business.controller

import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.lisservice.business.dto.CreationLabAnalyzerConfigParam
import vn.vietlife.lisservice.business.dto.UpdateLabAnalyzerConfigParam
import vn.vietlife.lisservice.business.service.LabAnalyzerConfigService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/lab-analyzer-configs")
class LabAnalyzerConfigController(
    private val labAnalyzerConfigService: LabAnalyzerConfigService
) {

    @GetMapping("{id}")
    fun findById(@PathVariable id: UUID) = BaseResponse(labAnalyzerConfigService.getById(id))

    @GetMapping("machine/{machineId}/exist")
    fun existByMachineId(@PathVariable machineId: UUID) = BaseResponse(labAnalyzerConfigService.existByMachineId(machineId))

    @GetMapping
    fun findAll(siteId: UUID, pageable: Pageable) =
        BaseResponse(labAnalyzerConfigService.findAllBySiteId(siteId, pageable))

    @PostMapping()
    fun create(
        @Valid @RequestBody param: CreationLabAnalyzerConfigParam
    ) = BaseResponse(labAnalyzerConfigService.create(param))

    @PutMapping("{id}")
    fun update(
        @PathVariable id: UUID,
        @Valid @RequestBody param: UpdateLabAnalyzerConfigParam
    ) = BaseResponse(labAnalyzerConfigService.update(id, param))
}