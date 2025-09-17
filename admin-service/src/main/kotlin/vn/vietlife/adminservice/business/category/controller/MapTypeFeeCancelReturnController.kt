package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.MapTypeFeeCancelReturnService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/map-type")
class MapTypeFeeCancelReturnController(
    private val mapTypeFeeCancelReturnService: MapTypeFeeCancelReturnService
) {
    @GetMapping("")
    fun getAll(): BaseResponse {
        return BaseResponse(mapTypeFeeCancelReturnService.getAll())
    }
}