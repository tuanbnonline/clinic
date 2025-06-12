package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchIcdRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.IcdDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Icd
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.IcdRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.utils.string.StringFormat

@Service
class IcdService(
    override val repository: IcdRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<Icd>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.ICD

    fun search(search: SearchIcdRequestDTO, pageable: Pageable): Page<IcdDTO> {
        return repository.search(search, pageable)
    }

    fun findActive(keyword: String) = repository.findActive(StringFormat.addWildcards(keyword))

    override fun validateCreate(entity: Icd): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}