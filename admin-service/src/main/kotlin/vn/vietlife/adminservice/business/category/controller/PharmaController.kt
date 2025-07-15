package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaRequestDTO
import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.service.impl.PharmaService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/pharmas")
class PharmaController(
    val pharmaService: PharmaService,
) {
    @GetMapping("/search")
    fun search(searchModel: SearchPharmaRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(pharmaService.search(searchModel, pageable))
    }

    @GetMapping("/search-simple")
    fun searchSimple(searchModel: SearchPharmaRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(pharmaService.searchSimple(searchModel, pageable))
    }

    @GetMapping("/pharma-code")
    fun getCodePharma(@RequestParam name: String): BaseResponse {
        return BaseResponse(pharmaService.getPharmaCode(name))
    }

    @GetMapping("/{id}")
    fun getPharmaById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(pharmaService.findById(id))
    }

    @PostMapping
    fun createPharma(@RequestBody entity: Pharma): BaseResponse {
        return BaseResponse(pharmaService.create(entity))
    }

    @PutMapping("/{id}")
    fun updatePharma(@PathVariable id: Long, @RequestBody entity: Pharma): BaseResponse {
        return BaseResponse(pharmaService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deletePharma(@PathVariable id: Long): BaseResponse {
        return BaseResponse(pharmaService.deleteById(id))
    }

    @GetMapping("/{id}/price")
    fun getPharmaPrice(@PathVariable id: Long, priceType: Long): BaseResponse {
        return BaseResponse(pharmaService.getPharmaPrice(id, priceType))
    }
}