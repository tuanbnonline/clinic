package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.dto.request.FeeCancelRequestDTO
import vn.vietlife.paymentservice.business.payment.service.FeeCancelService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-cancel")
class FeeCancelController(
    private val feeCancelService: FeeCancelService
) {
    @PostMapping("")
    fun createFeeCancel(
        @RequestBody feeCancelRequestDTO: FeeCancelRequestDTO?
    ) = BaseResponse(feeCancelService.createFeeCancel(feeCancelRequestDTO))

    @GetMapping("{serviceComboCustomerId}/get-by-combo")
    fun getLstFeeCancelByCombo(@PathVariable serviceComboCustomerId: UUID, pageable: Pageable) =
        BaseResponse(feeCancelService.getFeeCancelByCombo(serviceComboCustomerId, pageable))

    @GetMapping("{registerId}")
    fun getLstFeeCancelByRegisterId(@PathVariable registerId: UUID, pageable: Pageable) =
        BaseResponse(feeCancelService.getLstFeeCancelByRegisterId(registerId, pageable))

    @GetMapping("{patientId}/for-return")
    fun getLstFeeCancelReturn(
        @PathVariable patientId: UUID?,
        @RequestParam registerId: UUID?,
        @RequestParam typeCancel: String?
    ) = BaseResponse(feeCancelService.getLstFeeCancelForReturn(patientId, registerId, typeCancel))

    @GetMapping("{patientId}/for-return-combo")
    fun getFeeCancelReturnCombo(
        @PathVariable patientId: UUID?,
        @RequestParam serviceComboCustomerId: UUID?,
        @RequestParam typeCancel: String?
    ) = BaseResponse(feeCancelService.getFeeCancelForReturnCombo(patientId, serviceComboCustomerId, typeCancel))
}