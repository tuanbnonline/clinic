package vn.vietlife.adminservice.mobile.business.repository

import org.springframework.data.jpa.repository.JpaRepository
import vn.vietlife.adminservice.business.category.entity.Site
import java.util.UUID

interface MobileSiteRepository : JpaRepository<Site, UUID>, SiteRepositoryCustom {
}