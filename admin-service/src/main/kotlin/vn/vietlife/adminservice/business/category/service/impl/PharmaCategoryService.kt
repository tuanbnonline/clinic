package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PharmaCategoryDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.PharmaCategory
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.PharmaCategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class PharmaCategoryService(
    override val repository: PharmaCategoryRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<PharmaCategory>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.PHARMA_CATEGORY

    override fun validateCreate(entity: PharmaCategory): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    override fun findAllActive(): MutableList<PharmaCategoryDTO> {
        return repository.searchCommon(
            SearchModel(isActive = true), Pageable.unpaged(
                Sort.by(
                    Sort.Order(Sort.Direction.ASC, "orderNum"),
                    Sort.Order(Sort.Direction.ASC, "name"),
                )
            )
        ).content
    }
}