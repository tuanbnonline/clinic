package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineInteractionRequest
import vn.vietlife.adminservice.business.category.entity.MedicineInteraction
import vn.vietlife.adminservice.business.category.service.impl.MedicineInteractionService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/medicine-interactions")
class MedicineInteractionController(
    val medicineInteractionService: MedicineInteractionService,
) {
    @GetMapping("/search")
    fun searchMedicineInteraction(search: SearchMedicineInteractionRequest, pageable: Pageable): BaseResponse {
        return BaseResponse(medicineInteractionService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getMedicineInteractionById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medicineInteractionService.findById(id))
    }

    @PostMapping
    fun createMedicineInteraction(@Validated @RequestBody entity: MedicineInteraction): BaseResponse {
        return BaseResponse(medicineInteractionService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateMedicineInteraction(
        @PathVariable id: Long,
        @Validated @RequestBody entity: MedicineInteraction
    ): BaseResponse {
        return BaseResponse(medicineInteractionService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteMedicineInteraction(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medicineInteractionService.deleteById(id))
    }
}