package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionDiscountTierRequest
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionDiscountTierRequest
import vn.vietlife.customerservice.business.promotion.service.PromotionDiscountTierService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/promotion-discount-tier")
class PromotionDiscountTierController(
    private val promotionDiscountTierService: PromotionDiscountTierService,
) {
    @GetMapping
    fun getPromotionDiscountTier(search: SearchPromotionDiscountTierRequest, pageable: Pageable) =
        BaseResponse(promotionDiscountTierService.getPromotionDiscountTier(search, pageable))


    @PostMapping
    fun createPromotionDiscountTier(@RequestBody @Validated request: PromotionDiscountTierRequest) = BaseResponse(
        promotionDiscountTierService.savePromotionDiscountTier(request.promotionId, request.discountTiers)
    )

    @GetMapping("/discount")
    fun getDiscountByServiceGroupIdAndPromotionIdAndIndex(
        @RequestParam serviceGroupId: UUID,
        @RequestParam promotionId: UUID,
        @RequestParam index: Int,
    ) = BaseResponse(
        promotionDiscountTierService.getDiscountByServiceGroupIdAndPromotionIdAndIndex(
            serviceGroupId,
            promotionId,
            index
        )
    )
}