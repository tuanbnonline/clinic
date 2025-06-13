package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.FeeCancelRequestDTO
import vn.vietlife.paymentservice.business.payment.service.FeeCancelService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee-cancel")
class FeeCancelController(
    private val feeCancelService: FeeCancelService
) {
    @PostMapping("")
    fun createFeeDiscount(
        @RequestBody feeCancelRequestDTO: FeeCancelRequestDTO?
    ): BaseResponse {
        return BaseResponse(feeCancelService.createFeeCancel(feeCancelRequestDTO))
    }
}