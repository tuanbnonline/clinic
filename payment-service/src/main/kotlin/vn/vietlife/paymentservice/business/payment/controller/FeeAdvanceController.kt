package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.FeeAdvanceRequestDTO
import vn.vietlife.paymentservice.business.payment.service.FeeAdvanceService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-advance")
class FeeAdvanceController(
    private val feeAdvanceService: FeeAdvanceService
) {

    @PostMapping("")
    fun createFeeAdvance(
        @RequestBody feeAdvanceRequestDTO: FeeAdvanceRequestDTO?
    ): BaseResponse {
        return BaseResponse(feeAdvanceService.createFeeAdvance(feeAdvanceRequestDTO))
    }

    @GetMapping("/{patientId}")
    fun getLstFeeAdvance(
        @PathVariable patientId: UUID,
        @RequestParam registerId: UUID?,
        @RequestParam serviceComboCustomerId: UUID?,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(
            feeAdvanceService.getLstFeeAdvance(patientId, registerId, serviceComboCustomerId, pageable)
        )
    }


    @GetMapping("total-payment/{patientId}/{registerId}")
    fun getTotalPayment(
        @PathVariable patientId: UUID, @PathVariable registerId: UUID
    ): BaseResponse {
        return BaseResponse(feeAdvanceService.getTotalPayment(patientId, registerId))
    }
}