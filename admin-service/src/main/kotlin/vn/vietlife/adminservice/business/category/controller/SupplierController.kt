package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SupplierGeneralRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SupplierRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.SupplierService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/suppliers")
class SupplierController(
    private val service: SupplierService
) {
    @GetMapping("/search")
    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(service.search(searchModel, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable("id") id: Long): BaseResponse {
        return BaseResponse(service.getById(id))
    }

    @GetMapping("/{id}/full-info")
    fun getFullInfoById(@PathVariable("id") id: Long): BaseResponse {
        return BaseResponse(service.getFullInfoById(id))
    }

    @PostMapping
    fun create(@RequestBody supplier: SupplierGeneralRequestDTO): BaseResponse {
        return BaseResponse(service.create(supplier))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable("id") id: Long, @RequestBody supplier: SupplierRequestDTO): BaseResponse {
        return BaseResponse(service.update(id, supplier))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable("id") id: Long): BaseResponse {
        return BaseResponse(service.delete(id))
    }

}