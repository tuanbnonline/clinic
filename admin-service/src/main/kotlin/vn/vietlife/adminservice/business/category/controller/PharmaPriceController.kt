package vn.vietlife.adminservice.business.category.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.PharmaPriceRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.PharmaPriceService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/pharma-price")
class PharmaPriceController(
    val pharmaPriceService: PharmaPriceService,
) {
    @PostMapping
    fun createPharmaPrice(@Validated @ModelAttribute pharmaPrice: PharmaPriceRequestDTO) =
        BaseResponse(pharmaPriceService.create(pharmaPrice))

    @PutMapping("/{id}")
    fun updatePharmaPrice(
        @PathVariable id: UUID,
        @Validated @ModelAttribute pharmaPrice: PharmaPriceRequestDTO,
    ) = BaseResponse(pharmaPriceService.update(id, pharmaPrice))

    @DeleteMapping("/{id}")
    fun deletePharmaPrice(
        @PathVariable id: UUID,
    ) = BaseResponse(pharmaPriceService.delete(id))

    @GetMapping("/{id}")
    fun getPharmaPrice(@PathVariable id: UUID) = BaseResponse(pharmaPriceService.findByIdDetail(id))

    @GetMapping("/search")
    fun search(dto: SearchModel, pageable: Pageable) = BaseResponse(pharmaPriceService.searchPharmaPrice(dto, pageable))

    @PostMapping("/{id}/approve")
    fun approvePharmaPrice(@PathVariable id: UUID) = BaseResponse(pharmaPriceService.approve(id))

    @PostMapping("/{id}/apply")
    fun applyServicePrice(@PathVariable id: UUID) = BaseResponse(pharmaPriceService.apply(id))

    @GetMapping("/export")
    fun export(
        searchModel: SearchModel,
        response: HttpServletResponse
    ) = BaseResponse(pharmaPriceService.exportJdbcStreaming(response, searchModel))
}