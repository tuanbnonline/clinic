package vn.vietlife.lisservice.business.controller

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.lisservice.business.service.TestResultService
import java.util.UUID

@RestController
@RequestMapping("api/v1/test-results")
class TestResultController(
    private val testResultService: TestResultService
) {
    @PostMapping("/{labAnalyzerId}/com-ports")
    fun processComportTestResult(@PathVariable labAnalyzerId: UUID, @RequestBody rawText: String) = testResultService.processComport(labAnalyzerId, rawText)


    @PostMapping("/{labAnalyzerId}/ethernet")
    fun processEthernetTestResult(@PathVariable labAnalyzerId: UUID, @RequestBody rawText: String) =
        testResultService.processEthernet(labAnalyzerId, rawText)
}