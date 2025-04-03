package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.UserSite
import vn.vietlife.adminservice.business.category.repository.UserSiteRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class UserSiteService(
    repository: UserSiteRepository,
    objectMapper: ObjectMapper
) : ACategoryService<UserSite>(repository, objectMapper) {
    override val categoryType: CategoryType
        get() = CategoryType.USER_SITE
}
