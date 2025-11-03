package vn.vietlife.paraclinicalservice.business.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paraclinicalservice.business.dto.request.ServiceResultFunctionalTestRequest
import vn.vietlife.paraclinicalservice.business.service.ServiceResultFunctionTestService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/service-result-function-test")
class ServiceResultFunctionTestController(
    private val serviceResultFunctionTestService: ServiceResultFunctionTestService
) {

    @GetMapping("/{serviceTypeCode}/completed")
    fun getAllCompleted(
        @PathVariable serviceTypeCode: String?,
        request: ServiceResultFunctionalTestRequest,
        pageable: Pageable,
    ) = BaseResponse(
        serviceResultFunctionTestService.getAllCompleted(serviceTypeCode, request, pageable)
    )

    @GetMapping("/{serviceResultFunctionTestId}/details")
    fun getDetail(
        @PathVariable serviceResultFunctionTestId: UUID?
    ) = BaseResponse(
        serviceResultFunctionTestService.getDetail(serviceResultFunctionTestId)
    )

    @GetMapping("/{registerServiceId}/infor-function-test")
    fun getInforByRegisterServiceId(
        @PathVariable registerServiceId: UUID?
    ) = BaseResponse(
        serviceResultFunctionTestService.getInforByRegisterServiceId(registerServiceId)
    )
}