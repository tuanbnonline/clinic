package vn.vietlife.adminservice.business.category.service.impl

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import vn.vietlife.adminservice.business.category.entity.CategoryType
import vn.vietlife.adminservice.business.category.entity.Site
import vn.vietlife.adminservice.business.category.repository.SiteRepository
import vn.vietlife.adminservice.business.category.service.ACategoryService

@Service
class SiteService(repository: SiteRepository, objectMapper: ObjectMapper) : ACategoryService<Site>(
    repository,
    objectMapper
) {
    override val categoryType: CategoryType
        get() = CategoryType.SITE
}
