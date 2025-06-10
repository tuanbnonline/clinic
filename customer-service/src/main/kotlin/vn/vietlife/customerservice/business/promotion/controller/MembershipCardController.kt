package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.CancelMembershipCardRequest
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardSerialRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO
import vn.vietlife.customerservice.business.promotion.service.MembershipCardService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/membership-cards")
class MembershipCardController(
    private val membershipCardService: MembershipCardService
) {
    @PostMapping
    fun create(@RequestBody request: MembershipCardRequestDTO): BaseResponse {
        return BaseResponse(membershipCardService.create(request))
    }

    @PutMapping("/{code}")
    fun update(@PathVariable code: String, @RequestBody request: MembershipCardRequestDTO): BaseResponse {
        return BaseResponse(membershipCardService.update(code, request))
    }

    @GetMapping("/{code}/details")
    fun getByIdDetail(@PathVariable code: String): BaseResponse {
        return BaseResponse(membershipCardService.getByCodeDetail(code))
    }

    @GetMapping("/{code}")
    fun getById(@PathVariable code: String): BaseResponse {
        return BaseResponse(membershipCardService.getByCode(code))
    }

    @GetMapping
    fun search(search: SearchMembershipCardDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(membershipCardService.search(search, pageable))
    }

    @GetMapping("/search-details")
    fun searchDetail(search: SearchMembershipCardDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(membershipCardService.searchDetail(search, pageable))
    }

    @DeleteMapping("/{code}")
    fun deleteById(@PathVariable code: String): BaseResponse {
        return BaseResponse(membershipCardService.deleteByCode(code))
    }

    @PostMapping("/issue")
    fun issueVoucher(@RequestBody request: MembershipCardSerialRequest): BaseResponse {
        return BaseResponse(membershipCardService.issueCard(request))
    }

    @PostMapping("/cancel")
    fun cancelCard(@RequestBody request: CancelMembershipCardRequest): BaseResponse {
        return BaseResponse(membershipCardService.cancelCard(request))
    }
}