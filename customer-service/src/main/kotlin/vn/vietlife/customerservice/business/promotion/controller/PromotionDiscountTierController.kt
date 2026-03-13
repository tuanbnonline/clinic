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
    @GetMapping("/service")
    fun getPromotionDiscountTierService(search: SearchPromotionDiscountTierRequest, pageable: Pageable) =
        BaseResponse(promotionDiscountTierService.getPromotionDiscountTierService(search, pageable))


    @PostMapping("/service")
    fun createPromotionDiscountTierService(@RequestBody @Validated request: PromotionDiscountTierRequest) =
        BaseResponse(
            promotionDiscountTierService.savePromotionDiscountTierService(request.promotionId, request.discountTiers)
    )

    @GetMapping("/service/discount")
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


    @GetMapping("/pharma")
    fun getPromotionDiscountTier(search: SearchPromotionDiscountTierRequest, pageable: Pageable) =
        BaseResponse(promotionDiscountTierService.getPromotionDiscountTierPharma(search, pageable))


    @PostMapping("/pharma")
    fun createPromotionDiscountTier(@RequestBody @Validated request: PromotionDiscountTierRequest) = BaseResponse(
        promotionDiscountTierService.savePromotionDiscountTierPharma(request.promotionId, request.discountTiers)
    )

    @GetMapping("/pharma/discount")
    fun getDiscountByPharmaGroupIdAndPromotionIdAndIndex(
        @RequestParam pharmaGroupId: UUID,
        @RequestParam promotionId: UUID,
        @RequestParam index: Int,
    ) = BaseResponse(
        promotionDiscountTierService.getDiscountByPharmaGroupIdAndPromotionIdAndIndex(
            pharmaGroupId,
            promotionId,
            index
        )
    )
}