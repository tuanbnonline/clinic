package vn.vietlife.lisservice.business.controller

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.lisservice.business.dto.HisModel
import vn.vietlife.lisservice.business.service.His2LisService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/his2lis")
class His2LisController(
    val his2LisService: His2LisService,
    val objectMapper: ObjectMapper
) {
    //từ his truyền dữ liệu sang
    @PostMapping
    fun saveHis(@RequestBody json: String): BaseResponse<Unit> {
        val hisModel = objectMapper.readValue(json, HisModel::class.java)
        return BaseResponse(his2LisService.saveHis(hisModel))
    }

}