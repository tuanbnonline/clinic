package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.FeeAdvanceRequestDTO
import vn.vietlife.paymentservice.business.payment.service.FeeAdvanceService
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
        @PathVariable patientId: Long, @PathVariable registerId: Long, pageable: Pageable
    ): BaseResponse {
        return BaseResponse(feeAdvanceService.getLstFeeAdvance(patientId, registerId, pageable))
    }
}