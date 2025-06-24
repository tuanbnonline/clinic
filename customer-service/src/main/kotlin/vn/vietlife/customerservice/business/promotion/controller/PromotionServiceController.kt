package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionServiceRequest
import vn.vietlife.customerservice.business.promotion.service.PromotionServiceService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("$ENDPOINT_PREFIX/promotion-services")
class PromotionServiceController(
    private val promotionServiceService: PromotionServiceService
) {


    @GetMapping
    fun getPromotionServices(@RequestParam programId: Long, pageable: Pageable): BaseResponse {
        return BaseResponse(promotionServiceService.findAllByProgramId(programId, pageable))
    }

    @PostMapping
    fun createPromotionService(@RequestBody request: PromotionServiceRequest): BaseResponse {
        return BaseResponse(
            promotionServiceService.savePromotionServices(request.programId, request.listServices)
        )
    }
}