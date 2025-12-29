package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.GroupCategory
import vn.vietlife.adminservice.business.category.exception.CategoryDuplicateCodeException
import vn.vietlife.adminservice.business.category.repository.GroupCategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import java.util.*

@Service
class GroupCategoryService(
    override val repository: GroupCategoryRepository,
//    private val groupCategoryCodeService: GroupCategoryCodeService,
    objectMapper: ObjectMapper,
) : ACategoryService<GroupCategory>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.GROUP_CATEGORY

    override fun validateCreate(entity: GroupCategory): Boolean {
        if (repository.findAllByCodeAndIsDeleted(entity.code!!).isNotEmpty()) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    override fun validateUpdate(id: UUID, entity: GroupCategory): Boolean {
        if (repository.existsByIdNotAndCodeAndIsDeleted(id, entity.code!!)) {
            throw CategoryDuplicateCodeException("duplicateCode", "Duplicate category code")
        }
        return true
    }

    override fun validateDelete(id: UUID): Boolean {
//        val entity = findById(id)
//        if (groupCategoryCodeService.findByCode(entity.code!!) != null) {
//            throw CategoryPermissionException("notAllowed", "Nhom danh muc he thong khong duoc xoa")
//        }
        return true
    }

    fun existsByCode(code: String): Boolean {
        return repository.existsByCode(code)
    }

    fun getByCodeIn(codes: List<String>) = repository.findByCodeInAndIsDeletedFalseAndIsActiveTrue(codes)
}