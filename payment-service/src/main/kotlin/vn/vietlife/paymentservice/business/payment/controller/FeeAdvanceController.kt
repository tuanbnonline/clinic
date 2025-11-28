package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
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
    ) = BaseResponse(feeAdvanceService.createFeeAdvance(feeAdvanceRequestDTO))

    @GetMapping("/{patientId}")
    fun getLstFeeAdvance(
        @PathVariable patientId: UUID,
        @RequestParam registerId: UUID?,
        @RequestParam serviceComboCustomerId: UUID?,
        pageable: Pageable
    ) = BaseResponse(
        feeAdvanceService.getLstFeeAdvance(patientId, registerId, serviceComboCustomerId, pageable)
    )

    @GetMapping("total-payment/{patientId}/{registerId}")
    fun getTotalPayment(
        @PathVariable patientId: UUID, @PathVariable registerId: UUID
    ) = BaseResponse(feeAdvanceService.getTotalPayment(patientId, registerId))

    @PutMapping("delete/{id}")
    fun delete(@PathVariable id: UUID) = BaseResponse(feeAdvanceService.delete(id))
}