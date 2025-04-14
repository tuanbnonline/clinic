package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.MedicineGroup
import vn.vietlife.adminservice.business.category.repository.MedicineGroupRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class MedicineGroupService(
    override val repository: MedicineGroupRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<MedicineGroup>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.MEDICINE_GROUP
}