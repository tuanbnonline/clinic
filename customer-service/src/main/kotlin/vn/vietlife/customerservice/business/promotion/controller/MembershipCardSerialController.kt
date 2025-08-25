package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.dto.request.AssignCustomerSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchCardSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO
import vn.vietlife.customerservice.business.promotion.service.MembershipCardSerialService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/membership-card-serials")
class MembershipCardSerialController(
    private val membershipCardSerialService: MembershipCardSerialService,
) {
    @GetMapping
    fun search(search: SearchCardSerialRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(membershipCardSerialService.search(search, pageable))
    }

    @PostMapping
    fun assignCustomer(@RequestBody request: AssignCustomerSerialRequest): BaseResponse {
        return BaseResponse(membershipCardSerialService.assignCustomer(request))
    }


    @GetMapping("/check-not-exists")
    fun checkNotExists(serial: String): BaseResponse {
        return BaseResponse(membershipCardSerialService.checkNotExists(serial))
    }
}