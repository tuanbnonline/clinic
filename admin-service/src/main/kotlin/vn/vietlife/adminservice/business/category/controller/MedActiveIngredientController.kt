package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchMedActiveIngredientRequestDTO
import vn.vietlife.adminservice.business.category.entity.MedActiveIngredient
import vn.vietlife.adminservice.business.category.service.impl.MedActiveIngredientService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/med-active-ingredients")
class MedActiveIngredientController(
    val medActiveIngredientService: MedActiveIngredientService
) {

    @GetMapping("/search")
    fun searchMedMedicineIngredient(
        searchModel: SearchMedActiveIngredientRequestDTO,
        pageable: Pageable
    ): BaseResponse {
        return BaseResponse(medActiveIngredientService.search(searchModel, pageable))
    }

    @GetMapping("/{id}")
    fun getMedMedicineIngredientById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medActiveIngredientService.findById(id))
    }

    @PostMapping
    fun createMedMedicineIngredient(@RequestBody entity: MedActiveIngredient): BaseResponse {
        return BaseResponse(medActiveIngredientService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateMedMedicineIngredient(@PathVariable id: Long, entity: MedActiveIngredient): BaseResponse {
        return BaseResponse(medActiveIngredientService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteMedMedicineIngredient(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medActiveIngredientService.deleteById(id))
    }
}