package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.MedicineDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Medicine
import vn.vietlife.adminservice.business.category.repository.MedicineRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class MedicineService(
    override val repository: MedicineRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Medicine>(repository, objectMapper) {
    fun search(searchModel: SearchMedicineRequestDTO, pageable: Pageable): Page<MedicineDTO> {
        return repository.search(searchModel, pageable)
    }

    override val categoryType: CategoryType
        get() = CategoryType.MEDICINE

}