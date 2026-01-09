package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.service.VoucherHistoryService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.UUID

@RestController
@RequestMapping("$ENDPOINT_PREFIX/voucher-history")
class VoucherHistoryController(
    private val voucherHistoryService: VoucherHistoryService
) {

    @GetMapping("total")
    fun getTotalAmount(@RequestParam voucherId: UUID) = BaseResponse(voucherHistoryService.getTotalAmount(voucherId))
}