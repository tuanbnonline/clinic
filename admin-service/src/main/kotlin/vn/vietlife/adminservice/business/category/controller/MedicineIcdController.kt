package vn.vietlife.adminservice.business.category.controller

import org.springframework.data.domain.Pageable
import org.springframework.web.bind.annotation.*
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineIcdRequestDTO
import vn.vietlife.adminservice.business.category.entity.MedicineIcd
import vn.vietlife.adminservice.business.category.service.impl.MedicineIcdService
import vn.vietlife.utils.payload.BaseResponse

@RestController
@RequestMapping("/api/v1/medicine-icds")
class MedicineIcdController(
    val medicineIcdService: MedicineIcdService,
) {
    @GetMapping("/search")
    fun searchMedicineIcd(search: SearchMedicineIcdRequestDTO, pageable: Pageable): BaseResponse {
        return BaseResponse(medicineIcdService.search(search, pageable))
    }

    @GetMapping("/{id}")
    fun getMedicineIcdById(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medicineIcdService.findById(id))
    }

    @PostMapping
    fun createMedicineIcd(@RequestBody entity: MedicineIcd): BaseResponse {
        return BaseResponse(medicineIcdService.create(entity))
    }

    @PutMapping("/{id}")
    fun updateMedicineIcd(@PathVariable id: Long, @RequestBody entity: MedicineIcd): BaseResponse {
        return BaseResponse(medicineIcdService.update(id, entity))
    }

    @DeleteMapping("/{id}")
    fun deleteMedicineIcd(@PathVariable id: Long): BaseResponse {
        return BaseResponse(medicineIcdService.deleteById(id))
    }
}