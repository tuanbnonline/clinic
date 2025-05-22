package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.CategorySearchModel
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class CategoryService(
    override val repository: CategoryRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Category>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.CATEGORY

    fun searchDetail(searchModel: CategorySearchModel, pageable: Pageable): Page<Category> {
        return repository.searchDetail(searchModel, pageable)
    }

    fun findAllActiveByGroupCode(groupCode: String) = repository.findAllActiveByGroupCode(groupCode)

    fun getById(id: Long) = repository.findByIdOrNull(id)

}