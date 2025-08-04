package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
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

    @GetMapping("{registerId}")
    fun getLstFeeCancelByPatientId(@PathVariable registerId: Long, pageable: Pageable): BaseResponse {
        return BaseResponse(feeCancelService.getLstFeeCancelByRegisterId(registerId, pageable))
    }
}