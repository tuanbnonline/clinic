package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.paymentservice.business.payment.service.FeeCancelDetailService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-cancel-detail")
class FeeCancelDetailController(
    private val feeCancelDetailService: FeeCancelDetailService
) {
    @GetMapping("{patientId}")
    fun getLstFeeCancelDetail(
        @PathVariable patientId: UUID,
        @RequestParam registerId: UUID?,
        @RequestParam serviceComboCustomerId: UUID?
    ) = BaseResponse(feeCancelDetailService.getLstFeeCancelDetail(patientId, registerId, serviceComboCustomerId))

    @PutMapping("delete/{id}")
    fun delete(@PathVariable id: UUID) = BaseResponse(feeCancelDetailService.delete(id))
}