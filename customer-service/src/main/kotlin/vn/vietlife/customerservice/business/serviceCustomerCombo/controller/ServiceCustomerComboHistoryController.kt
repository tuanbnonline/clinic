package vn.vietlife.customerservice.business.serviceCustomerCombo.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.serviceCustomerCombo.service.ServiceCustomerComboHistoryService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/service-customer-combo-histories")
class ServiceCustomerComboHistoryController(
    private val service: ServiceCustomerComboHistoryService,
) {
    @GetMapping
    fun searchByServiceCustomerComboIdAndServiceId(
        @RequestParam serviceCustomerComboId: Long,
        @RequestParam serviceId: Long,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(
            service.getByServiceCustomerComboIdAndServiceId(
                serviceCustomerComboId,
                serviceId,
                pageable
            )
        )
    }
}