package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.PutMapping
import vn.vietlife.adminservice.business.category.dto.request.ServiceAdditionalFeeRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.ServiceAdditionalFeeService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.adminservice.constant.SERVICE_ADDITIONAL_FEE
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("$ENDPOINT_PREFIX$SERVICE_ADDITIONAL_FEE")
class ServiceAdditionalFeeController(
    private val serviceAdditionalFeeService: ServiceAdditionalFeeService
) {

    @GetMapping("/{serviceId}")
    fun getServiceAdditionalFee(@PathVariable serviceId: UUID)
        = BaseResponse(serviceAdditionalFeeService.getServiceAdditionalFee(serviceId))

    @PostMapping("")
    fun createServiceAdditionalFee(
        @RequestBody serviceAdditionalFeeRequestDTO: ServiceAdditionalFeeRequestDTO
    ) = BaseResponse(
        serviceAdditionalFeeService.createServiceAdditionalFee(
            serviceAdditionalFeeRequestDTO
        )
    )

    @PutMapping("")
    fun updateServiceAdditionalFee(
        @RequestBody serviceAdditionalFeeRequestDTO: ServiceAdditionalFeeRequestDTO
    ) = BaseResponse(
        serviceAdditionalFeeService.updateServiceAdditionalFee(
            serviceAdditionalFeeRequestDTO
        )
    )

}