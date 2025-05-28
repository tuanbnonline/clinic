package vn.vietlife.outpatientservice.business.register.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.outpatientservice.business.register.dto.request.CustomerRequest
import vn.vietlife.outpatientservice.business.register.dto.request.PatientSearchRequestDTO
import vn.vietlife.outpatientservice.business.register.service.CustomerService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/customers")
class CustomerController(
    val patientService: vn.vietlife.outpatientservice.business.register.service.PatientService,
    val customerService: CustomerService
) {

    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(patientService.findById(id))
    }

    @PostMapping
    fun createCustomer(@RequestBody request: CustomerRequest): BaseResponse {
        return BaseResponse(customerService.createCustomer(request))
    }

    @GetMapping
    fun searchPatient(search: PatientSearchRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(patientService.search(search, pageable))
    }
}