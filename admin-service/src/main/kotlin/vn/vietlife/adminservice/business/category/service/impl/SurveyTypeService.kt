package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.SurveyType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.SurveyTypeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class SurveyTypeService(
    override val repository: SurveyTypeRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<SurveyType>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.SURVEY_TYPE

    override fun validateCreate(entity: SurveyType): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    //    fun search(search: SearchIcdGroupRequestDTO, pageable: Pageable): Page<IcdGroupDTO> {
//        return repository.search(search, pageable)
//    }
}