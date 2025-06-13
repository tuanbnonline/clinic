package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponse
import vn.vietlife.paymentservice.business.payment.dto.response.RegisterServiceResponseDTO
import vn.vietlife.paymentservice.business.payment.service.FeeService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee")
class FeeController(
    val feeService: FeeService
) {

    @GetMapping("/{registerId}/rs-payment")
    fun getLstRegisterServiceByPatientId(@PathVariable registerId: Long): BaseResponse {
        return BaseResponse(feeService.getLstRSByPatientIdAndRegisterId(registerId))
    }

    @PostMapping("")
    fun saveFee(
        @RequestBody lstDTO: List<RegisterServiceResponseDTO>?
    ): BaseResponse {
        return BaseResponse(feeService.saveFee(lstDTO))
    }

    @GetMapping("/{patientId}/{registerId}/fee")
    fun getLstFeeByPatientId(@PathVariable patientId: Long, @PathVariable registerId: Long): BaseResponse {
        return BaseResponse(feeService.getLstFee(patientId, registerId))
    }
}