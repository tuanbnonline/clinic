package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SupplierGeneralRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SupplierRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.SupplierService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
    fun getById(@PathVariable("id") id: UUID): BaseResponse {
        return BaseResponse(service.getById(id))
    }

    @GetMapping("/{id}/full-info")
    fun getFullInfoById(@PathVariable("id") id: UUID): BaseResponse {
        return BaseResponse(service.getFullInfoById(id))
    }

    @PostMapping
    fun create(@RequestBody supplier: SupplierGeneralRequestDTO): BaseResponse {
        return BaseResponse(service.create(supplier))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable("id") id: UUID, @RequestBody supplier: SupplierRequestDTO): BaseResponse {
        return BaseResponse(service.update(id, supplier))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable("id") id: UUID): BaseResponse {
        return BaseResponse(service.delete(id))
    }

}