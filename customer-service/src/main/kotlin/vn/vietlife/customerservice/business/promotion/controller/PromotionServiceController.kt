package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionServiceRequest
import vn.vietlife.customerservice.business.promotion.service.PromotionServiceService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("$ENDPOINT_PREFIX/promotion-services")
class PromotionServiceController(
    private val promotionServiceService: PromotionServiceService
) {


    @GetMapping
    fun getPromotionServices(@RequestParam programId: UUID, pageable: Pageable): BaseResponse {
        return BaseResponse(promotionServiceService.findAllByProgramId(programId, pageable))
    }

    @PostMapping
    fun createPromotionService(@RequestBody request: PromotionServiceRequest): BaseResponse {
        return BaseResponse(
            promotionServiceService.savePromotionServices(request.programId, request.listServices)
        )
    }
}