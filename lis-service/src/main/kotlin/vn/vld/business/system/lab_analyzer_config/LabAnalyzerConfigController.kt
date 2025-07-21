package vn.vld.business.system.lab_analyzer_config

import jakarta.validation.Valid
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.rananu.spring.mvc.annotation.Result

@RestController
@RequestMapping("api/v1/lab-analyzer-configs")
class LabAnalyzerConfigController(
    private val labAnalyzerConfigService: LabAnalyzerConfigService
) {

    @Result
    @GetMapping("{id}")
    fun findById(@PathVariable id: Long): LabAnalyzerConfigResult {
        return labAnalyzerConfigService.getById(id)
    }

    @GetMapping
    @Result
    fun findAll(siteId: Long, pageable: Pageable): List<LabAnalyzerConfigProj> {
        return labAnalyzerConfigService.findAllBySiteId(siteId, pageable)
    }


    @Result
    @PutMapping("{id}")
    fun update(
        @PathVariable id: Long,
        @Valid @RequestBody param: UpdateLabAnalyzerConfigParam
    ): LabAnalyzerConfigResult {
        return labAnalyzerConfigService.update(id, param)
    }

}