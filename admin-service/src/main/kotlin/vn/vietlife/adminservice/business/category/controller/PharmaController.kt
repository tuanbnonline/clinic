package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineRequestDTO
import vn.vietlife.adminservice.business.category.entity.Pharma
import vn.vietlife.adminservice.business.category.service.impl.PharmaService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/pharma")
class PharmaController(
    val pharmaService: PharmaService,
) {
    @GetMapping("/search")
    fun search(searchModel: SearchMedicineRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(pharmaService.search(searchModel, pageable))
    }


    @GetMapping("/{id}")
    fun getMedicineById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(pharmaService.findById(id))
    }

    @PostMapping
    fun createMedicine(@RequestBody entity: Pharma): BaseResponse {
        return BaseResponse(pharmaService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateMedicine(@PathVariable id: Long, @RequestBody entity: Pharma): BaseResponse {
        return BaseResponse(pharmaService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteMedicine(@PathVariable id: Long): BaseResponse {
        return BaseResponse(pharmaService.deleteById(id))
    }
}