package vn.vietlife.adminservice.business.category.controller

import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.entity.MedicineIcd
import vn.vietlife.adminservice.business.category.service.impl.MedicineIcdService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/medicine-icds")
class MedicineIcdController(
    val medicineIcdService: MedicineIcdService,
) {
    @GetMapping("/search")
    fun searchMedMedicine(): BaseResponse {
        return BaseResponse(medicineIcdService.findAll())
    }

    @GetMapping("/{id}")
    fun getMedMedicineByIdIngredient(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medicineIcdService.findById(id))
    }

    @PostMapping
    fun createMedMedicineIngredient(entity: MedicineIcd): BaseResponse {
        return BaseResponse(medicineIcdService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateMedMedicineIngredient(@PathVariable id: Long, entity: MedicineIcd): BaseResponse {
        return BaseResponse(medicineIcdService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteMedMedicineIngredient(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medicineIcdService.deleteById(id))
    }
}