package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchSupplierRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SupplierContactRequestDTO
import vn.vietlife.adminservice.business.category.service.impl.SupplierContactService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/supplier-contacts")
class SupplierContactController(
    private val service: SupplierContactService,
) {
    @GetMapping("/search")
    fun search(searchModel: SearchSupplierRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(service.search(searchModel, pageable))
    }

    @GetMapping("/{id}")
    fun getById(@PathVariable("id") id: Long): BaseResponse {
        return BaseResponse(service.getById(id))
    }

    @PostMapping
    fun create(@RequestBody supplierContact: SupplierContactRequestDTO): BaseResponse {
        return BaseResponse(service.create(supplierContact))
    }

    @PutMapping("/{id}")
    fun update(@PathVariable("id") id: Long, @RequestBody supplierContact: SupplierContactRequestDTO): BaseResponse {
        return BaseResponse(service.update(id, supplierContact))
    }

    @DeleteMapping("/{id}")
    fun delete(@PathVariable("id") id: Long): BaseResponse {
        return BaseResponse(service.delete(id))
    }

}