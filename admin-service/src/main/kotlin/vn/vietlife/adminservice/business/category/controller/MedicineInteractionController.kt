package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineInteractionRequest
import vn.vietlife.adminservice.business.category.entity.MedicineInteraction
import vn.vietlife.adminservice.business.category.service.impl.MedicineInteractionService
import vn.vietlife.utils.payload.BaseResponse
import java.util.*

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
    fun getMedicineInteractionById(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(medicineInteractionService.findById(id))
    }

    @PostMapping
    fun createMedicineInteraction(@Validated @RequestBody entity: MedicineInteraction): BaseResponse {
        return BaseResponse(medicineInteractionService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateMedicineInteraction(
        @PathVariable id: UUID,
        @Validated @RequestBody entity: MedicineInteraction
    ): BaseResponse {
        return BaseResponse(medicineInteractionService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteMedicineInteraction(@PathVariable id: UUID): BaseResponse {
        return BaseResponse(medicineInteractionService.deleteById(id))
    }
}