package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.request.SearchIcdGroupRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.IcdGroupDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.IcdGroup
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.IcdGroupRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class IcdGroupService(
    override val repository: IcdGroupRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<IcdGroup>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.ICD_GROUP


    fun search(search: SearchIcdGroupRequestDTO, pageable: Pageable): Page<IcdGroupDTO> {
        return repository.search(search, pageable)
    }

    override fun validateCreate(entity: IcdGroup): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }
}