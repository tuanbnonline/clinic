package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.service.FeeDiscountDetailService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-discount-detail")
class DiscountDetailController(
    private val feeDiscountDetailService: FeeDiscountDetailService
) {

    @GetMapping("{discountId}")
    fun getAllByDiscountId(@PathVariable discountId: UUID): BaseResponse {
        return BaseResponse(feeDiscountDetailService.getAllByDiscountId(discountId))
    }
}