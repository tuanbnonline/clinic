package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.ModelAttribute
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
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
    fun createPharmaPrice(@ModelAttribute pharmaPrice: PharmaPriceRequestDTO) =
        BaseResponse(pharmaPriceService.create(pharmaPrice))

    @PutMapping("/{id}")
    fun updatePharmaPrice(
        @PathVariable id: UUID,
        @ModelAttribute pharmaPrice: PharmaPriceRequestDTO,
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
}