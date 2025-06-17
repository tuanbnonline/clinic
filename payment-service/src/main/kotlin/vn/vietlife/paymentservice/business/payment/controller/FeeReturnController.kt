package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.FeeReturnRequest
import vn.vietlife.paymentservice.business.payment.service.FeeReturnService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee-return")
class FeeReturnController(
    val feeReturnService: FeeReturnService
) {

    @GetMapping("/{patientId}/{registerId}")
    fun getLstFeeReturnByPatientIdAndRegisterId(
        @PathVariable patientId: Long,
        @PathVariable registerId: Long
    ): BaseResponse {
        return BaseResponse(feeReturnService.getLstFeeReturnByPatientIdAndRegisterId(patientId, registerId))
    }

    @PostMapping("")
    fun saveFee(
        @RequestBody feeReturnRequest: FeeReturnRequest?
    ): BaseResponse {
        return BaseResponse(feeReturnService.saveFeeReturn(feeReturnRequest))
    }
}