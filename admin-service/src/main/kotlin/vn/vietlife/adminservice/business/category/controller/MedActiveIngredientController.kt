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
import vn.vietlife.adminservice.business.category.dto.request.SearchMedActiveIngredientRequestDTO
import vn.vietlife.adminservice.business.category.entity.MedActiveIngredient
import vn.vietlife.adminservice.business.category.service.impl.MedActiveIngredientService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
    fun getMedMedicineIngredientById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(medActiveIngredientService.findById(id))
    }

    @PostMapping
    fun createMedMedicineIngredient(@RequestBody entity: MedActiveIngredient): BaseResponse {
        return BaseResponse(medActiveIngredientService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateMedMedicineIngredient(@PathVariable id: UUID, entity: MedActiveIngredient): BaseResponse {
        return BaseResponse(medActiveIngredientService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteMedMedicineIngredient(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(medActiveIngredientService.deleteById(id))
    }
}