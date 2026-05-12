package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.BaseCategoryExportDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.SurveyType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.export.config.SurveyTypeExportConfig
import vn.vietlife.adminservice.business.category.repository.SurveyTypeRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.service.BaseExportService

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

    override fun createExportService(): BaseExportService<SearchModel, *> {
        return object : BaseExportService<SearchModel, BaseCategoryExportDTO>(
            jdbcExcelExportServiceCategory,
            jdbcStreamingServiceCategory
        ) {

            override val clazz = BaseCategoryExportDTO::class.java

            override val config = SurveyTypeExportConfig

            override fun buildSql(search: SearchModel): Pair<String, List<Any>> {
                return repository.buildExportSqlSurveyType()
            }
        }
    }

    //    fun search(search: SearchIcdGroupRequestDTO, pageable: Pageable): Page<IcdGroupDTO> {
//        return repository.search(search, pageable)
//    }
}