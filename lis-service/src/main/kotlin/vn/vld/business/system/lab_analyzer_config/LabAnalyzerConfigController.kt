//package vn.vld.business.system.lab_analyzer_config
//
//import jakarta.validation.Valid
//import org.springframework.data.domain.Pageable
//import org.springframework.web.bind.annotation.*
//
//@RestController
//@RequestMapping("api/v1/lab-analyzer-configs")
//class LabAnalyzerConfigController(
//    private val labAnalyzerConfigService: LabAnalyzerConfigService
//) {
//
//    @GetMapping("{id}")
//    fun findById(@PathVariable id: UUID): LabAnalyzerConfigResult {
//        return labAnalyzerConfigService.getById(id)
//    }
//
//    @GetMapping
//    fun findAll(siteId: UUID, pageable: Pageable): List<LabAnalyzerConfigProj> {
//        return labAnalyzerConfigService.findAllBySiteId(siteId, pageable)
//    }
//
//
//    @PutMapping("{id}")
//    fun update(
//        @PathVariable id: UUID,
//        @Valid @RequestBody param: UpdateLabAnalyzerConfigParam
//    ): LabAnalyzerConfigResult {
//        return labAnalyzerConfigService.update(id, param)
//    }
//
//}