package vn.vietlife.adminservice.business.category.service.impl

import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.*
import vn.vietlife.adminservice.business.category.repository.SiteRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class SiteService(repository: SiteRepository) : ACategoryService<Site>(repository) {
    override val categoryType: CategoryType
        get() = CategoryType.SITE
}
