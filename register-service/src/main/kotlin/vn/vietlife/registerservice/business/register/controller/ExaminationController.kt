package vn.vietlife.registerservice.business.register.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.registerservice.business.register.service.RegisterServiceService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/examination")
class ExaminationController(
    private val registerServiceService: RegisterServiceService
) {

    @GetMapping("/search")
    fun search(): BaseResponse {
        return BaseResponse(registerServiceService.search())
    }
}