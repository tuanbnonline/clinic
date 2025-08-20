package vn.vietlife.customerservice.business.promotion.controller;

import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipHistoryRequestRequest
import vn.vietlife.customerservice.business.promotion.service.MembershipHistoryService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/membership-history")
class MembershipHistoryController(
    private val service: MembershipHistoryService
) {
    @PostMapping
    fun create(@RequestBody request: MembershipHistoryRequestRequest): BaseResponse {
        return BaseResponse(service.create(request))
    }
}
