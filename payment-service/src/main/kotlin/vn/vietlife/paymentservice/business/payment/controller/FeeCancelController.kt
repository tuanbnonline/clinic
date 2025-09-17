package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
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
    ): BaseResponse {
        return BaseResponse(feeCancelService.createFeeCancel(feeCancelRequestDTO))
    }

    @GetMapping("{serviceComboCustomerId}/get-by-combo")
    fun getLstFeeCancelByCombo(@PathVariable serviceComboCustomerId: UUID, pageable: Pageable): BaseResponse {
        return BaseResponse(feeCancelService.getFeeCancelByCombo(serviceComboCustomerId, pageable))
    }

    @GetMapping("{registerId}")
    fun getLstFeeCancelByRegisterId(@PathVariable registerId: UUID, pageable: Pageable): BaseResponse {
        return BaseResponse(feeCancelService.getLstFeeCancelByRegisterId(registerId, pageable))
    }

    @GetMapping("{patientId}/for-return")
    fun getLstFeeCancelReturn(
        @PathVariable patientId: UUID?,
        @RequestParam registerId: UUID?,
        @RequestParam typeCancel: String?
    ): BaseResponse {
        return BaseResponse(feeCancelService.getLstFeeCancelForReturn(patientId, registerId, typeCancel))
    }

    @GetMapping("{patientId}/for-return-combo")
    fun getFeeCancelReturnCombo(
        @PathVariable patientId: UUID?,
        @RequestParam serviceComboCustomerId: UUID?,
        @RequestParam typeCancel: String?
    ): BaseResponse {
        return BaseResponse(feeCancelService.getFeeCancelForReturnCombo(patientId,serviceComboCustomerId, typeCancel))
    }
}