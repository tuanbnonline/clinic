package vn.vietlife.customerservice.business.serviceCustomerCombo.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.ServiceComboCustomerMemberRequestDTO
import vn.vietlife.customerservice.business.serviceCustomerCombo.service.ServiceComboCustomerMemberService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/service-combo-customer-member")
class ServiceComboCustomerMemberController(
    private val serviceComboCustomerMemberService: ServiceComboCustomerMemberService
) {

    @GetMapping("list/{serviceComboCustomerId}")
    fun list(@PathVariable serviceComboCustomerId: UUID, pageable: Pageable) =
        BaseResponse(serviceComboCustomerMemberService.list(serviceComboCustomerId, pageable))

    @PostMapping
    fun create(@RequestBody request: ServiceComboCustomerMemberRequestDTO) =
        BaseResponse(serviceComboCustomerMemberService.create(request))

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody request: ServiceComboCustomerMemberRequestDTO) =
        BaseResponse(serviceComboCustomerMemberService.update(id, request))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID) =
        BaseResponse(serviceComboCustomerMemberService.delete(id))

    @GetMapping("detail/{id}")
    fun detail(@PathVariable id: UUID) =
        BaseResponse(serviceComboCustomerMemberService.detail(id))
}