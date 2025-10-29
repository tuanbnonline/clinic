package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.business.dto.request.ServiceResultRadiologyRequest
import vn.vietlife.paraclinicalservice.business.service.ServiceResultRadiologyService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-result-radiology")
class ServiceResultRadiologyController(
    private val serviceResultRadiologyService: ServiceResultRadiologyService
) {

    @GetMapping("/{serviceTypeCode}/completed")
    fun getAllCompleted(
        @PathVariable serviceTypeCode: String?,
        request: ServiceResultRadiologyRequest,
        pageable: Pageable,
    ) = BaseResponse(
        serviceResultRadiologyService.getAllCompleted(serviceTypeCode, request, pageable)
    )

    @GetMapping("/{serviceResultRadiologyId}/details")
    fun getDetail(
        @PathVariable serviceResultRadiologyId: UUID?
    ) = BaseResponse(
        serviceResultRadiologyService.getDetail(serviceResultRadiologyId)
    )

    @GetMapping("/{registerServiceId}/get-by-register-service-id")
    fun getInforByRegisterServiceId(
        @PathVariable registerServiceId: UUID?
    ) = BaseResponse(
        serviceResultRadiologyService.getInforByRegisterServiceId(registerServiceId)
    )
}