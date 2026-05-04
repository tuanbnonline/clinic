package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.dto.CategorySearchModel
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.BaseCategoryExportDTO
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.export.config.CategoryExportConfig
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.service.BaseExportService
import java.util.*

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
    fun findAllActiveByGroupId(groupId: UUID) = repository.findAllActiveByGroupId(groupId)

    fun getById(id: UUID) = repository.findByIdOrNull(id)
    fun getByCode(code: String) = repository.findByCodeAndIsDeletedFalseAndIsActiveTrue(code)

    override fun validateCreate(entity: Category): Boolean {
        if (entity.groupId == null || entity.code == null) {
            return true
        }
        val sameCodeEntities = repository.findAllByGroupIdAndCodeAndIsDeleted(entity.groupId!!, entity.code!!)
        if (sameCodeEntities.isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Mã danh mục bị trùng")
        }
        return true
    }

    override fun validateUpdate(id: UUID, entity: Category): Boolean {
        if (entity.groupId == null || entity.code == null) {
            return true
        }
        //Những thằng khác có cùng code và cùng group
        val sameCodeEntities = repository.findAllByGroupIdAndCodeAndIsDeleted(entity.groupId!!, entity.code!!)
        //Nếu tìm được 1 thằng có code giống mà khác id thì báo lỗi
        if (sameCodeEntities.any { it.id != id }) {
            throw CategoryDuplicateCodeException("duplicateCode", "Mã danh mục bị trùng")
        }
        return true
    }

    fun getByCodeIn(codes: List<String>) = repository.findByCodeInAndIsDeletedFalseAndIsActiveTrue(codes)

    fun findByNameAndParentId(groupCode: String, parentId: UUID) = repository.findByNameAndParentId(groupCode, parentId)

    fun getListByGroupCode(groupCode: String) = repository.findByGroupCode(groupCode)

    override fun createExportService(): BaseExportService<SearchModel, *> {
        return object : BaseExportService<SearchModel, BaseCategoryExportDTO>(
            jdbcExcelExportServiceCategory,
            jdbcStreamingServiceCategory
        ) {

            override val clazz = BaseCategoryExportDTO::class.java

            override val config = CategoryExportConfig

            override fun buildSql(search: SearchModel): Pair<String, List<Any>> {
                return repository.buildExportSql(search)
            }
        }
    }
}