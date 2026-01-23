package vn.vietlife.lisservice.business.controller

import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.lisservice.business.dto.UpdateLabAnalyzerConfigParam
import vn.vietlife.lisservice.business.service.LabAnalyzerConfigService
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("/api/v1/lab-analyzer-configs")
class LabAnalyzerConfigController(
    private val labAnalyzerConfigService: LabAnalyzerConfigService
) {

    @GetMapping("{id}")
    fun findById(@PathVariable id: UUID) = BaseResponse(labAnalyzerConfigService.getById(id))

    @GetMapping
    fun findAll(siteId: UUID, pageable: Pageable) =
        BaseResponse(labAnalyzerConfigService.findAllBySiteId(siteId, pageable))

    @PutMapping("{id}")
    fun update(
        @PathVariable id: UUID,
        @Valid @RequestBody param: UpdateLabAnalyzerConfigParam
    ) = BaseResponse(labAnalyzerConfigService.update(id, param))
}