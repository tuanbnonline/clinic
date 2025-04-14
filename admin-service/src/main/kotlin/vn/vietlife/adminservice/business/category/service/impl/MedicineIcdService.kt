package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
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
}