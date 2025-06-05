package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.service.FeeDiscountService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee-discount")
class DiscountController(
    private val feeDiscountService: FeeDiscountService
) {

    @PostMapping("")
    fun createFeeDiscount(
        @RequestBody feeDiscountRequestDTO: FeeDiscountRequestDTO?
    ): BaseResponse {
        return BaseResponse(feeDiscountService.createFeeDiscount(feeDiscountRequestDTO))
    }

    @GetMapping("/{patientId}")
    fun getLstFeeDiscountByPatientId(@PathVariable patientId: Long): BaseResponse {
        return BaseResponse(feeDiscountService.getLstFeeDiscountByPatientId(patientId))
    }
}