package vn.vietlife.customerservice.business.servicecustomercombo.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.servicecustomercombo.dto.request.ServiceComboCustomerMemberRequestDTO
import vn.vietlife.customerservice.business.servicecustomercombo.service.ServiceComboCustomerMemberService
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