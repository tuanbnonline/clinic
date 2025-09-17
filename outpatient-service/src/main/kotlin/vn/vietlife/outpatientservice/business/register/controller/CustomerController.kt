package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.register.dto.request.CustomerRequest
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.service.CustomerService
import vn.vietlife.outpatientservice.business.register.service.PatientService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/customers")
class CustomerController(
    val patientService: PatientService,
    val customerService: CustomerService
) {

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(patientService.findById(id))
    }

    @GetMapping("/{id}/detail")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(customerService.getByIdDetail(id))
    }

    @GetMapping("/{id}/general")
    fun getByIdGeneral(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(customerService.findByIdGeneral(id))
    }

    @PostMapping
    fun createCustomer(@RequestBody request: CustomerRequest): BaseResponse {
        return BaseResponse(customerService.createCustomer(request))
    }

    @GetMapping
    fun searchPatient(search: PatientSearchRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(customerService.search(search, pageable))
    }

    @PutMapping("/{id}")
    fun updateCustomer(@PathVariable id: UUID, @RequestBody request: CustomerRequest): BaseResponse {
        return BaseResponse(customerService.updateCustomer(id, request))
    }
}