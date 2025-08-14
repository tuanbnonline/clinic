package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.service.VoucherPublishService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/voucher-publish")
class VoucherPublishController(
    private val voucherPublishService: VoucherPublishService
) {
    @GetMapping
    fun getAllByVoucherId(voucherId: UUID): BaseResponse {
        return BaseResponse(voucherPublishService.getAllByVoucherId(voucherId = voucherId))
    }
}