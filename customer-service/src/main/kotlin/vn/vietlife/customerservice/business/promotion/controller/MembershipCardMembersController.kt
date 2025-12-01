package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardMemberRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardMemberRequest
import vn.vietlife.customerservice.business.promotion.service.MembershipCardMemberService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/membership-card-members")
class MembershipCardMembersController(
    private val membershipCardMemberService: MembershipCardMemberService,
) {

    @PostMapping
    fun createMembershipCardMember(
        @RequestBody request: MembershipCardMemberRequest,
    ) = BaseResponse(membershipCardMemberService.createMembershipCardMember(request))

    @DeleteMapping("/{id}")
    fun deleteMembershipCardMember(
        @PathVariable id: UUID,
    ) = BaseResponse(membershipCardMemberService.deleteMembershipCardMember(id))

    @GetMapping
    fun getMembershipCardMember(
        search: SearchMembershipCardMemberRequest,
    ) = BaseResponse(membershipCardMemberService.getMembershipCardMember(search))
}