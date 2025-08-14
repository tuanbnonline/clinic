package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.PharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaPriceDetailRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchPricePresRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.PharmaPriceDetailService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/pharma-price-details")
class PharmaPriceDetailController(
    private val pharmaPriceDetailService: PharmaPriceDetailService,
) {

    @GetMapping("/search")
    fun search(request: SearchPharmaPriceDetailRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(pharmaPriceDetailService.search(request, pageable))
    }

    @GetMapping("/history")
    fun history(request: SearchPharmaPriceDetailRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(pharmaPriceDetailService.viewHistory(request, pageable))
    }


    @PostMapping("/save-all")
    fun saveAll(
        @RequestBody dto: PharmaPriceDetailRequestDTO
    ): BaseResponse {
        return BaseResponse(pharmaPriceDetailService.save(dto))
    }

    @GetMapping("/search-price-pres")
    fun searchPricePres(search: SearchPricePresRequestDTO): BaseResponse {
        return BaseResponse(pharmaPriceDetailService.searchPricePres(search))
    }
}