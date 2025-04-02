package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Role
import vn.vietlife.adminservice.business.category.repository.RoleRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class RoleService(repository: RoleRepository) : ACategoryService<Role>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.ROLE
}
