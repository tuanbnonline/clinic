package vn.vietlife.business.lis.test_result

import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.*


@RestController
@RequestMapping("api/v1/test-results")
class TestResultController(
    private val testResultService: TestResultService
) {

    @PostMapping("/{id}/com-ports")
    fun processTestResult(@PathVariable id: UUID, @RequestBody rawText: String): String? {
        return testResultService.process(id, rawText)
    }
}