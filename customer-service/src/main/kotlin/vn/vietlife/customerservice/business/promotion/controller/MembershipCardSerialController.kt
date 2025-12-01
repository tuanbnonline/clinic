package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.AssignCustomerSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchCardSerialRequest
import vn.vietlife.customerservice.business.promotion.service.MembershipCardSerialService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/membership-card-serials")
class MembershipCardSerialController(
    private val membershipCardSerialService: MembershipCardSerialService,
) {
    @GetMapping
    fun search(search: SearchCardSerialRequest, pageable: Pageable) =
        BaseResponse(membershipCardSerialService.search(search, pageable))

    @GetMapping("/with-members")
    fun searchWithMember(search: SearchCardSerialRequest, pageable: Pageable) =
        BaseResponse(membershipCardSerialService.searchWithMember(search, pageable))

    @PostMapping
    fun assignCustomer(@RequestBody request: AssignCustomerSerialRequest) =
        BaseResponse(membershipCardSerialService.assignCustomer(request))

    @GetMapping("/check-not-exists")
    fun checkNotExists(serial: String) = BaseResponse(membershipCardSerialService.checkNotExists(serial))

    @GetMapping("/close-member-serials")
    fun searchCloseMemberCard(search: SearchCardSerialRequest, pageable: Pageable) =
        BaseResponse(membershipCardSerialService.searchCloseMemberCard(search, pageable))

    @GetMapping("/{id}")
    fun getMembershipSerialById(@PathVariable id: UUID) = BaseResponse(membershipCardSerialService.getById(id))
}