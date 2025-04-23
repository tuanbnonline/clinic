package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchMedicineIcdRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.MedicineIcdDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.MedicineIcd
import vn.vietlife.adminservice.business.category.repository.MedicineIcdRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class MedicineIcdService(
    override val repository: MedicineIcdRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<MedicineIcd>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.MEDICINE_ICD

    override fun create(entity: MedicineIcd): MedicineIcd {
        return super.create(entity)
    }

    override fun deleteById(id: Long): Long {
        return super.deleteById(id)
    }

    fun search(search: SearchMedicineIcdRequestDTO, pageable: Pageable): Page<MedicineIcdDTO> {
        return repository.search(search, pageable)
    }
}