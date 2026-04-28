package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.BaseCategoryExportDTO
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.ExamReason
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.exception.CategoryValidateException
import vn.vietlife.adminservice.business.category.repository.ExamReasonRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.export.config.ExamReasonExportConfig
import vn.vietlife.service.BaseExportService
import vn.vietlife.utils.string.StringFormat

@Service
class ExamReasonService(
    override val repository: ExamReasonRepository,
    objectMapper: ObjectMapper,
) : ACategoryService<ExamReason>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.EXAM_REASON

    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ExamReason> {
        searchModel.code = StringFormat.addWildcards(searchModel.code)
        searchModel.name = StringFormat.addWildcards(searchModel.name)
        searchModel.keyword = StringFormat.addWildcards(searchModel.keyword)
        return repository.searchCommon(searchModel, pageable)
    }

    override fun validateCreate(entity: ExamReason): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    override fun create(entity: ExamReason): ExamReason {
//        if (repository.existsByNameAndIsDeletedFalseAndIsActiveTrue(entity.name!!)) {
//            throw CategoryDuplicateCodeException("duplicateName", "Duplicate category name")
//        }
        if (entity.code.isNullOrEmpty()) {
            entity.code = generateCode()
        }
        return repository.save(entity)
    }

    fun generateCode(): String {
        val maxNumber = repository.findMaxCodeNumber() ?: 0
        if (maxNumber >= 999999) {
            throw CategoryValidateException("examReasonCodeInvalid", "Code range exceeded (ER000001 - ER999999)")
        }
        val nextNumber = maxNumber + 1
        return "ER" + nextNumber.toString().padStart(6, '0')
    }

    fun findActive(keyword: String) = repository.findActive(StringFormat.addWildcards(keyword))

    override fun createExportService(): BaseExportService<SearchModel, *> {
        return object : BaseExportService<SearchModel, BaseCategoryExportDTO>(
            jdbcExcelExportServiceCategory,
            jdbcStreamingServiceCategory
        ) {

            override val clazz = BaseCategoryExportDTO::class.java

            override val config = ExamReasonExportConfig

            override fun buildSql(search: SearchModel): Pair<String, List<Any>> {
                return repository.buildExportSql(search)
            }
        }
    }
}
