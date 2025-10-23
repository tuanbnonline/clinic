package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.CancelMembershipCardRequest
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardPublishRequest
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.request.SearchMembershipCardDTO
import vn.vietlife.customerservice.business.promotion.service.MembershipCardService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/membership-cards")
class MembershipCardController(
    private val membershipCardService: MembershipCardService
) {
    @PostMapping
    fun create(@RequestBody request: MembershipCardRequestDTO): BaseResponse {
        return BaseResponse(membershipCardService.create(request))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody request: MembershipCardRequestDTO): BaseResponse {
        return BaseResponse(membershipCardService.update(id, request))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(membershipCardService.getByIdDetail(id))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(membershipCardService.getById(id))
    }

    @GetMapping
    fun search(search: SearchMembershipCardDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(membershipCardService.search(search, pageable))
    }

    @GetMapping("/search-details")
    fun searchDetail(search: SearchMembershipCardDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(membershipCardService.searchDetail(search, pageable))
    }

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(membershipCardService.deleteById(id))
    }

    @PostMapping("/issue")
    fun issueVoucher(@RequestBody request: MembershipCardPublishRequest): BaseResponse {
        return BaseResponse(membershipCardService.issueCard(request))
    }

    @PostMapping("/cancel")
    fun cancelCard(@RequestBody request: CancelMembershipCardRequest): BaseResponse {
        return BaseResponse(membershipCardService.cancelCard(request))
    }

//    @GetMapping("get-all-cards-by-ids")
//    fun getAllCardByCardSerialIds(@RequestParam ids: List<UUID>): BaseResponse {
//        return BaseResponse(membershipCardService.getAllServiceComboByServiceCustomerComboIds(ids))
//    }
}