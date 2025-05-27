package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.domain.AbstractPersistable_.id
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.MembershipCardRequestDTO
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
        return BaseResponse(membershipCardService.update(id, request))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: Long): BaseResponse {
        return BaseResponse(membershipCardService.getByIdDetail(id))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(membershipCardService.getById(id))
    }

    @GetMapping
    fun search(search: SearchMembershipCardDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(membershipCardService.search(search, pageable))
    }

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(membershipCardService.deleteById(id))
    }
}