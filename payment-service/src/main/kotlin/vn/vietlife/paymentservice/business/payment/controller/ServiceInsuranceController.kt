package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.InsuranceRequest
import vn.vietlife.paymentservice.business.payment.service.ServiceInsuranceService
import vn.vietlife.utils.payload.BaseResponse


@RestController
@RequestMapping("/api/v1/service-insurance")
class ServiceInsuranceController(
    val serviceInsuranceService: ServiceInsuranceService
) {

    @PostMapping("")
    fun saveLst(@RequestBody lstInsuranceRequest: List<InsuranceRequest>) : BaseResponse {
        return BaseResponse(serviceInsuranceService.saveLstInsurance(lstInsuranceRequest))
    }
}