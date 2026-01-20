package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SupplierGeneralRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.SupplierService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

@RestController
@RequestMapping("/api/v1/suppliers")
class SupplierController(
    private val service: SupplierService,
) {
    @GetMapping("/search")
    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable) =
        BaseResponse(service.search(searchModel, pageable))

    @GetMapping("/{id}")
    fun getById(@PathVariable("id") id: UUID) = BaseResponse(service.getById(id))

    @GetMapping("/{id}/full-info")
    fun getFullInfoById(@PathVariable("id") id: UUID) = BaseResponse(service.getFullInfoById(id))

    @PostMapping
    fun create(@RequestBody @Validated supplier: SupplierGeneralRequestDTO) = BaseResponse(service.create(supplier))

    @PutMapping("/{id}")
    fun update(@PathVariable("id") id: UUID, @RequestBody @Validated supplier: SupplierGeneralRequestDTO) =
        BaseResponse(service.update(id, supplier))

    @DeleteMapping("/{id}")
    fun delete(@PathVariable("id") id: UUID) = BaseResponse(service.delete(id))
}