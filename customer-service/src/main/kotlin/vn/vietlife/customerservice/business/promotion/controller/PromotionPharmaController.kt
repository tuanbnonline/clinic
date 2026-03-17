package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionPharmaRequest
import vn.vietlife.customerservice.business.promotion.service.PromotionPharmaService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/promotion-pharmas")
class PromotionPharmaController(
    private val promotionPharmaService: PromotionPharmaService,
) {
    @GetMapping
    fun getPromotionServices(@RequestParam programId: UUID, pageable: Pageable) =
        BaseResponse(promotionPharmaService.findAllByProgramId(programId, pageable))

    @PostMapping
    fun savePromotionPharmas(@RequestBody request: PromotionPharmaRequest) = BaseResponse(
        promotionPharmaService.savePromotionPharmas(request.programId, request.pharmas)
    )
}