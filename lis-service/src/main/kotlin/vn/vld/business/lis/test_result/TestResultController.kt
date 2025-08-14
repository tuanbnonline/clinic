//package vn.vld.business.lis.test_result
//
//import org.springframework.data.domain.Page
//import org.springframework.data.domain.Pageable
//import org.springframework.web.bind.annotation.*
//import vn.vld.business.lis.test_result.dto.CreationLabAnalyzerParam
//import vn.vld.business.lis.test_result.dto.LabAnalyzerResult
//import vn.vld.business.lis.test_result.dto.UpdateLabAnalyzerParam
//
//
//@RestController
//@RequestMapping("api/v1/lab-analyzers")
//class TestResultController(
//    private val testResultService: TestResultService
//) {
//
//    @GetMapping("/{id}")
//    fun findById(@PathVariable id: UUID): LabAnalyzerResult {
//        return LabAnalyzerResult();
//    }
//
////    @GetMapping
////    fun findAll(pageable: Pageable): Page<LabAnalyzerResult> {
////        return testResultService.findAll(pageable)
////    }
////
////    @PostMapping
////    fun create(param: CreationLabAnalyzerParam): LabAnalyzerResult {
////        return testResultService.create(param)
////    }
////
////    @PostMapping("/{id}/com-ports")
////    fun processResultTest(@PathVariable id: UUID, @RequestBody rawText: String): String? {
////        return testResultService.process(id, rawText)
////    }
////
////    @PutMapping("/{id}")
////    fun update(param: UpdateLabAnalyzerParam): LabAnalyzerResult {
////        return testResultService.update(param)
////    }
//}