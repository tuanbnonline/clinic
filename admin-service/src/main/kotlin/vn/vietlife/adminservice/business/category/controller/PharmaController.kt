package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaRequestDTO
import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.service.impl.PharmaService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
    fun getPharmaById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(pharmaService.findById(id))
    }

    @PostMapping
    fun createPharma(@RequestBody entity: Pharma): BaseResponse {
        return BaseResponse(pharmaService.create(entity))
    }

    @PutMapping("/{id}")
    fun updatePharma(@PathVariable id: UUID, @RequestBody entity: Pharma): BaseResponse {
        return BaseResponse(pharmaService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deletePharma(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(pharmaService.deleteById(id))
    }

    @GetMapping("/{id}/price")
    fun getPharmaPrice(@PathVariable id: UUID, priceType: UUID): BaseResponse {
        return BaseResponse(pharmaService.getPharmaPrice(id, priceType))
    }
}