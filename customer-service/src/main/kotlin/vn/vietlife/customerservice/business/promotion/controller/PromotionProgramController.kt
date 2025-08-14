package vn.vietlife.customerservice.business.promotion.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.customerservice.business.promotion.dto.request.PromotionProgramRequestDTO
import vn.vietlife.customerservice.business.promotion.dto.request.SearchPromotionProgramDTO
import vn.vietlife.customerservice.business.promotion.service.PromotionProgramService
import vn.vietlife.customerservice.constant.ENDPOINT_PREFIX
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("${ENDPOINT_PREFIX}/promotion-programs")
class PromotionProgramController(
    private val promotionProgramService: PromotionProgramService,
) {
    @GetMapping
    fun search(search: SearchPromotionProgramDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(promotionProgramService.search(search, pageable))
    }

    @GetMapping("/search-detail")
    fun searchAllDetail(search: SearchPromotionProgramDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(promotionProgramService.searchAllDetail(search, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(promotionProgramService.getById(id))
    }

    @PostMapping
    fun create(@Validated @RequestBody request: PromotionProgramRequestDTO): BaseResponse {
        return BaseResponse(promotionProgramService.create(request))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @RequestBody request: PromotionProgramRequestDTO): BaseResponse {
        return BaseResponse(promotionProgramService.update(id, request))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(promotionProgramService.delete(id))
    }
}