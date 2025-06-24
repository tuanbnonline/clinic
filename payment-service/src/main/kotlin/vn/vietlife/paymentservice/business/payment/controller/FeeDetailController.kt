package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.service.FeeDetailService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee-detail")
class FeeDetailController(
    val feeDetailService: FeeDetailService
) {
    @GetMapping("/{feeId}")
    fun getLstFeeByRegisterId(@PathVariable feeId: Long): BaseResponse {
        return BaseResponse(feeDetailService.getLstFeeDetailByFeeId(feeId))
    }
}