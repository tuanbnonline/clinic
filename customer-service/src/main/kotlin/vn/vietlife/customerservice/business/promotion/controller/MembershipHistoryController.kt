package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.service.MembershipHistoryService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/membership-history")
class MembershipHistoryController(
    private val membershipHistoryService: MembershipHistoryService
) {

    @GetMapping("total")
    fun getTotalAmount(@RequestParam membershipCardId: UUID) = BaseResponse(membershipHistoryService.getTotalAmount(membershipCardId))

}