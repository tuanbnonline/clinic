package vn.vietlife.customerservice.business.servicecustomercombo.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.servicecustomercombo.dto.request.ComboServiceCustomerUpdateUsageCount
import vn.vietlife.customerservice.business.servicecustomercombo.service.ServiceCustomerComboDetailService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/service-customer-combo-details")
class ServiceCustomerComboDetailController(
    private val service: ServiceCustomerComboDetailService,
) {
    @GetMapping
    fun searchByServiceCustomerComboId(
        @RequestParam serviceCustomerComboId: UUID,
        pageable: Pageable
    ) = BaseResponse(service.getByServiceCustomerComboId(serviceCustomerComboId, pageable))

    @PutMapping("/update-usage-count-service")
    fun updateUsageCount(
        @RequestBody lstComboDetail: List<ComboServiceCustomerUpdateUsageCount>,
        @RequestParam serviceComboCustomerId: UUID?
    ) = BaseResponse(service.updateUsageCount(lstComboDetail, serviceComboCustomerId))

    @GetMapping("/{serviceCustomerComboId}")
    fun getAllByServiceCustomerComboId(
        @PathVariable serviceCustomerComboId: UUID
    ) = BaseResponse(service.getAllByServiceComboCustomerId(serviceCustomerComboId))
}