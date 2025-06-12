package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.IcdChapter
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.IcdChapterRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class IcdChapterService(
    override val repository: IcdChapterRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<IcdChapter>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.ICD_CHAPTER

    override fun validateCreate(entity: IcdChapter): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}