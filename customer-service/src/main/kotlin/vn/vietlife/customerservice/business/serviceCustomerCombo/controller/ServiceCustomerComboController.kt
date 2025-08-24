package vn.vietlife.customerservice.business.serviceCustomerCombo.controller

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
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.SearchServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.serviceCustomerCombo.dto.request.ServiceCustomerComboRequestDTO
import vn.vietlife.customerservice.business.serviceCustomerCombo.service.ServiceCustomerComboService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/service-customer-combos")
class ServiceCustomerComboController(
    private val serviceCustomerComboService: ServiceCustomerComboService
) {

    @GetMapping
    fun search(search: SearchServiceCustomerComboRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(serviceCustomerComboService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(serviceCustomerComboService.getById(id))
    }

    @GetMapping("/{id}/details")
    fun getByIdDetail(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(serviceCustomerComboService.getByIdDetail(id))
    }

    @PostMapping
    fun create(@RequestBody request: ServiceCustomerComboRequestDTO): BaseResponse {
        return BaseResponse(serviceCustomerComboService.createServiceCustomerCombo(request))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody request: ServiceCustomerComboRequestDTO): BaseResponse {
        return BaseResponse(serviceCustomerComboService.updateServiceCustomerCombo(id, request))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(serviceCustomerComboService.deleteById(id))
    }

    @PutMapping("/payment-status")
    fun updatePaymentStatus(@RequestParam serviceComboCustomerId: UUID): BaseResponse {
        return BaseResponse(serviceCustomerComboService.updatePaymentStatus(serviceComboCustomerId))
    }

    @GetMapping("/{patientId}/search")
    fun getByPatientId(@PathVariable patientId: UUID): BaseResponse {
        return BaseResponse(serviceCustomerComboService.getByPatientId(patientId))
    }
}