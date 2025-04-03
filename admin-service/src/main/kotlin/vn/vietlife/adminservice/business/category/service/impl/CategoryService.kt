package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class CategoryService(
    repository: CategoryRepository, objectMapper: ObjectMapper,
) : ACategoryService<Category>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.CATEGORY
}