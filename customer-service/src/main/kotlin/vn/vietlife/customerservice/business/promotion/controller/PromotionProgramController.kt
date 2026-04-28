package vn.vietlife.customerservice.business.promotion.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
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
    fun search(search: SearchPromotionProgramDTO, pageable: Pageable) =
        BaseResponse(promotionProgramService.search(search, pageable))

    @GetMapping("/search-detail")
    fun searchAllDetail(search: SearchPromotionProgramDTO, pageable: Pageable) =
        BaseResponse(promotionProgramService.searchAllDetail(search, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable id: UUID) = BaseResponse(promotionProgramService.getById(id))

    @PostMapping
    fun create(@Validated @RequestBody request: PromotionProgramRequestDTO) =
        BaseResponse(promotionProgramService.create(request))

    @PutMapping("/{id}")
    fun update(@PathVariable id: UUID, @Validated @RequestBody request: PromotionProgramRequestDTO) =
        BaseResponse(promotionProgramService.update(id, request))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable id: UUID) = BaseResponse(promotionProgramService.delete(id))

    @GetMapping("/search-detail/export")
    fun export(search: SearchPromotionProgramDTO, response: HttpServletResponse) =
        promotionProgramService.exportJdbcStreaming(search, response)
}