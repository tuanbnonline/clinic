package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.service.PromotionVoucherService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/promotion-voucher")
class PromotionVoucherController(
    private val promotionVoucherService: PromotionVoucherService,
) {

    @GetMapping("by-serial")
    fun getPromotionVoucherByVoucherSerial(@RequestParam serial: String) =
        BaseResponse(promotionVoucherService.getByVoucherSerial(serial))
}