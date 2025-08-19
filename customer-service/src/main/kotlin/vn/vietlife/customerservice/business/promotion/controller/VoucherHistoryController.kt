package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.VoucherHistoryRequest
import vn.vietlife.customerservice.business.promotion.service.VoucherHistoryService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/voucher-history")
class VoucherHistoryController(
    private val voucherHistoryService: VoucherHistoryService
) {

    @PostMapping
    fun create(@RequestBody request: VoucherHistoryRequest): BaseResponse {
        return BaseResponse(voucherHistoryService.create(request))
    }
}