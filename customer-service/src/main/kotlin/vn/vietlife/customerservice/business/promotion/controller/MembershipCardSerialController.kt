package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.AssignCustomerSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchVoucherSerialRequest
import vn.vietlife.customerservice.business.promotion.service.MembershipCardSerialService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/membership-card-serials")
class MembershipCardSerialController(
    private val membershipCardSerialService: MembershipCardSerialService,
) {
    @GetMapping
    fun search(search: SearchVoucherSerialRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(membershipCardSerialService.search(search, pageable))
    }

    @PostMapping
    fun assignCustomer(@RequestBody request: AssignCustomerSerialRequest): BaseResponse {
        return BaseResponse(membershipCardSerialService.assignCustomer(request))
    }
}