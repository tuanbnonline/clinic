package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.GroupCategory
import vn.vietlife.adminservice.business.category.exception.CategoryPermissionException
import vn.vietlife.adminservice.business.category.repository.GroupCategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.service.GroupCategoryCodeService

@Service
class GroupCategoryService(
    repository: GroupCategoryRepository,
    private val groupCategoryCodeService: GroupCategoryCodeService, objectMapper: ObjectMapper,
) : ACategoryService<GroupCategory>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.GROUP_CATEGORY

    override fun validateUpdate(id: Long, entity: GroupCategory): Boolean {
        if (entity.code == null) return true
        if (groupCategoryCodeService.findByCode(entity.code!!) != null) {
            throw CategoryPermissionException("notAllowed", "Nhom danh muc he thong khong duoc update")
        }
        return true
    }

    override fun validateDelete(id: Long): Boolean {
        val entity = findById(id)
        if (groupCategoryCodeService.findByCode(entity.code!!) != null) {
            throw CategoryPermissionException("notAllowed", "Nhom danh muc he thong khong duoc xoa")
        }
        return true
    }
}