package vn.vietlife.adminservice.business.category.controller

import jakarta.servlet.http.HttpServletResponse
import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchPharmaRequestDTO
import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.service.impl.PharmaService
import vn.vietlife.utils.feign.dto.request.admin.SearchPharmaFeignRequest
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/pharmas")
class PharmaController(
    val pharmaService: PharmaService,
) {
    @GetMapping("/search")
    fun search(searchModel: SearchPharmaRequestDTO, pageable: Pageable) =
        BaseResponse(pharmaService.search(searchModel, pageable))

    @GetMapping("/search-simple")
    fun searchSimple(searchModel: SearchPharmaRequestDTO, pageable: Pageable) =
        BaseResponse(pharmaService.searchSimple(searchModel, pageable))

//    @GetMapping("/pharma-code")
//    fun getCodePharma(): BaseResponse {
//        return BaseResponse(pharmaService.generateCode())
//    }

    @GetMapping("/{id}")
    fun getPharmaById(@PathVariable id: UUID) = BaseResponse(pharmaService.findById(id))

    @PostMapping
    fun createPharma(
        @Validated @RequestBody entity: Pharma,
    ) = BaseResponse(pharmaService.create(entity))

    @PutMapping("/{id}")
    fun updatePharma(@PathVariable id: UUID, @RequestBody entity: Pharma) =
        BaseResponse(pharmaService.update(id, entity))

    @DeleteMapping("/{id}")
    fun deletePharma(@PathVariable id: UUID) = BaseResponse(pharmaService.deleteById(id))

    @GetMapping("/{id}/price")
    fun getPharmaPrice(@PathVariable id: UUID, priceType: UUID) =
        BaseResponse(pharmaService.getPharmaPrice(id, priceType))

    @GetMapping("/list-all")
    fun getAllPharma() = BaseResponse(pharmaService.getAllPharma())

    @GetMapping("/{id}/units")
    fun getAllPharmaUnits(@PathVariable id: UUID) = BaseResponse(pharmaService.getAllPharmaUnits(id))

    @GetMapping("/export")
    fun export(
        searchModel: SearchPharmaRequestDTO,
        response: HttpServletResponse
    ) = BaseResponse(pharmaService.exportJdbcStreaming(response, searchModel))

    @PostMapping("/get-all-by-codes")
    fun getAllPharmaByCodes(
        searchModel: SearchPharmaFeignRequest,
    ) = BaseResponse(pharmaService.getPharmaByCodes(searchModel.codes))
}