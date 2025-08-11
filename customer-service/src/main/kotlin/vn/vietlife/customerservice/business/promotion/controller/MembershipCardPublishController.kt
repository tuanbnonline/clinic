package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.service.MembershipCardPublishService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/membership-publish")
class MembershipCardPublishController(
    private val membershipPublishService: MembershipCardPublishService,
) {
    @GetMapping
    fun getAllByMembershipCardId(membershipId: Long): BaseResponse {
        return BaseResponse(membershipPublishService.getAllByMembershipCardId(membershipId = membershipId))
    }
}