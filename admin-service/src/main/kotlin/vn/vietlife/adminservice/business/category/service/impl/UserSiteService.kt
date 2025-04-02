package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.UserSite
import vn.vietlife.adminservice.business.category.repository.UserSiteRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class UserSiteService(repository: UserSiteRepository) : ACategoryService<UserSite>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.USER_SITE
}
