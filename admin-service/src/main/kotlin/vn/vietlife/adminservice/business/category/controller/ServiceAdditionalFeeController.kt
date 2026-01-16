package vn.vietlife.adminservice.business.category.controller

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.ServiceAdditionalFeeRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.ServiceAdditionalFeeService
import vn.vietlife.adminservice.constant.ENDPOINT_PREFIX
import vn.vietlife.adminservice.constant.SERVICE_ADDITIONAL_FEE
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
        @Valid @RequestBody serviceAdditionalFeeRequestDTO: ServiceAdditionalFeeRequestDTO
    ) = BaseResponse(
        serviceAdditionalFeeService.createServiceAdditionalFee(
            serviceAdditionalFeeRequestDTO
        )
    )

    @PutMapping("")
    fun updateServiceAdditionalFee(
        @Valid @RequestBody serviceAdditionalFeeRequestDTO: ServiceAdditionalFeeRequestDTO
    ) = BaseResponse(
        serviceAdditionalFeeService.updateServiceAdditionalFee(
            serviceAdditionalFeeRequestDTO
        )
    )

}