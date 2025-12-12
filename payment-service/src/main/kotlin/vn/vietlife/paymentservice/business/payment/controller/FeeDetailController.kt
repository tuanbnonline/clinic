package vn.vietlife.paymentservice.business.payment.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.core.constant.outpatient.RegisterServiceStatus
import vn.vietlife.paymentservice.business.payment.service.FeeDetailService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/fee-detail")
class FeeDetailController(
    val feeDetailService: FeeDetailService
) {
    @GetMapping("/{feeId}")
    fun getLstFeeByRegisterId(@PathVariable feeId: UUID, @RequestParam status: RegisterServiceStatus?) =
        BaseResponse(feeDetailService.getLstFeeDetailByFeeId(feeId, status))

    @GetMapping("/by-fee-ids")
    fun getLstFeeByRegisterId(@RequestParam lstFeeId: List<UUID>, @RequestParam status: RegisterServiceStatus?, pageable: Pageable) =
        BaseResponse(feeDetailService.getLstFeeDetailByFeeIdsIn(lstFeeId, status, pageable))
}