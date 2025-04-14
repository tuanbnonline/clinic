package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Icd
import vn.vietlife.adminservice.business.category.repository.IcdRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class IcdService(
    override val repository: IcdRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Icd>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.ICD
}