package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.service.impl.PharmaGroupService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/pharma-groups")
class PharmaGroupController(
    private val pharmaGroupService: PharmaGroupService
) {
    @GetMapping("/get-all-details")
    fun getAllDetail(): BaseResponse {
        return BaseResponse(pharmaGroupService.findAllDetails())
    }

}