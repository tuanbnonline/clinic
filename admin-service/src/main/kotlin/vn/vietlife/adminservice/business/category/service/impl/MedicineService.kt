package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Medicine
import vn.vietlife.adminservice.business.category.repository.MedicineRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class MedicineService(
    override val repository: MedicineRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Medicine>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.MEDICINE

}