package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineRequestDTO
import vn.vietlife.adminservice.business.category.entity.Medicine
import vn.vietlife.adminservice.business.category.service.impl.MedicineService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/medicines")
class MedicineController(
    val medicineService: MedicineService,
) {
    @GetMapping("/search")
    fun search(searchModel: SearchMedicineRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(medicineService.search(searchModel, pageable))
    }


    @GetMapping("/{id}")
    fun getMedicineById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medicineService.findById(id))
    }

    @PostMapping
    fun createMedicine(@RequestBody entity: Medicine): BaseResponse {
        return BaseResponse(medicineService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateMedicine(@PathVariable id: Long, @RequestBody entity: Medicine): BaseResponse {
        return BaseResponse(medicineService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteMedicine(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medicineService.deleteById(id))
    }
}