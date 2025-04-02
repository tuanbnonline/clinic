package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.exception.CategoryPermissionException
import vn.vietlife.adminservice.business.category.repository.CategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService
import vn.vietlife.adminservice.business.category.service.GroupCategoryCodeService

@Service
class CategoryService(
    repository: CategoryRepository,
) : ACategoryService<Category>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.CATEGORY
}