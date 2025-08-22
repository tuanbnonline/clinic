package vn.vietlife.business.lis

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.business.lis.test_result.dto.HisModel

@RestController
@RequestMapping("/api/v1/lis-test-result")
class LisTestResultController(
    val lisTestResultService: LisTestResultService,
    val objectMapper: ObjectMapper
) {
    //his truyền dữ liệu sang
    @PostMapping("/his")
    fun saveHis(@RequestBody json: String) {
        val hisModel = objectMapper.readValue(json, HisModel::class.java)
        lisTestResultService.saveHis(hisModel)
    }

}
