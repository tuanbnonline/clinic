package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.MedicineType
import vn.vietlife.adminservice.business.category.repository.MedicineTypeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class MedicineTypeService(
    override val repository: MedicineTypeRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<MedicineType>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.MEDICINE_TYPE
}