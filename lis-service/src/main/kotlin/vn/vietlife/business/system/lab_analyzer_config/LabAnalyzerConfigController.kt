package vn.vietlife.business.system.lab_analyzer_config

import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("/api/v1/lab-analyzer-configs")
class LabAnalyzerConfigController(
    private val labAnalyzerConfigService: LabAnalyzerConfigService
) {

    @GetMapping("{id}")
    fun findById(@PathVariable id: UUID): Any {
        return BaseResponse(labAnalyzerConfigService.getById(id))
    }

    @GetMapping
    fun findAll(siteId: UUID, pageable: Pageable): Any {
        return BaseResponse(labAnalyzerConfigService.findAllBySiteId(siteId, pageable))
    }


    @PutMapping("{id}")
    fun update(
        @PathVariable id: UUID,
        @Valid @RequestBody param: UpdateLabAnalyzerConfigParam
    ): Any {
        return BaseResponse(labAnalyzerConfigService.update(id, param))
    }

}