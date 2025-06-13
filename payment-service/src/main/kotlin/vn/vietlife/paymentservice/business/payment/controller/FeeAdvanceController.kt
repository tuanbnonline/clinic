package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.dto.request.FeeAdvanceRequestDTO
import vn.vietlife.paymentservice.business.payment.dto.request.FeeDiscountRequestDTO
import vn.vietlife.paymentservice.business.payment.service.FeeAdvanceService
import vn.vietlife.paymentservice.business.payment.service.FeeDiscountService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/fee-advance")
class FeeAdvanceController(
    private val feeAdvanceService: FeeAdvanceService
) {

    @PostMapping("")
    fun createFeeDiscount(
        @RequestBody feeAdvanceRequestDTO: FeeAdvanceRequestDTO?
    ): BaseResponse {
        return BaseResponse(feeAdvanceService.createFeeAdvance(feeAdvanceRequestDTO))
    }

    @GetMapping("/{patientId}/{registerId}")
    fun getLstFeeAdvance(
        @PathVariable patientId: Long, @PathVariable registerId: Long
    ): BaseResponse {
        return BaseResponse(feeAdvanceService.getLstFeeAdvance(patientId, registerId))
    }
}