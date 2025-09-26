package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.paymentservice.business.payment.service.FeeCancelDetailService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-cancel-detail")
class FeeCancelDetailController(
    private val feeCancelDetailService: FeeCancelDetailService
) {

    @GetMapping("{patientId}")
    fun getLstFeeCancelDetail(@PathVariable patientId: UUID, @RequestParam registerId: UUID?, @RequestParam serviceComboCustomerId: UUID?): BaseResponse {
        return BaseResponse(feeCancelDetailService.getLstFeeCancelDetail(patientId, registerId, serviceComboCustomerId))
    }
}