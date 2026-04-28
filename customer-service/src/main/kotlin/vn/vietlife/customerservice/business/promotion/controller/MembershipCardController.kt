package vn.vietlife.customerservice.business.promotion.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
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
    fun create(@RequestBody request: MembershipCardRequestDTO) = BaseResponse(membershipCardService.create(request))

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody request: MembershipCardRequestDTO) =
        BaseResponse(membershipCardService.update(id, request))

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID) = BaseResponse(membershipCardService.getByIdDetail(id))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(membershipCardService.getById(id))

    @GetMapping
    fun search(search: SearchMembershipCardDTO, pageable: Pageable) =
        BaseResponse(membershipCardService.search(search, pageable))

    @GetMapping("/search-details")
    fun searchDetail(search: SearchMembershipCardDTO, pageable: Pageable) =
        BaseResponse(membershipCardService.searchDetail(search, pageable))

    @DeleteMapping("/{id}")
    fun deleteById(@PathVariable id: UUID) = BaseResponse(membershipCardService.deleteById(id))

    @PostMapping("/issue")
    fun issueVoucher(@RequestBody request: MembershipCardPublishRequest) =
        BaseResponse(membershipCardService.issueCard(request))

    @PostMapping("/cancel")
    fun cancelCard(@RequestBody request: CancelMembershipCardRequest) =
        BaseResponse(membershipCardService.cancelCard(request))

    @GetMapping("get-all-cards-by-ids")
    fun getAllCardByCardSerialIds(@RequestParam ids: List<UUID>): BaseResponse<Int> =
        BaseResponse(membershipCardService.getAllServiceComboByServiceCustomerComboIds(ids))

    @GetMapping("/search-details/export")
    fun export(searchModel: SearchMembershipCardDTO, response: HttpServletResponse) =
        membershipCardService.exportJdbcStreaming(searchModel, response)
}