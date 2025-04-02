package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.GroupCategory
import vn.vietlife.adminservice.business.category.repository.GroupCategoryRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class GroupCategoryService(repository: GroupCategoryRepository) : ACategoryService<GroupCategory>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.GROUP_CATEGORY

}