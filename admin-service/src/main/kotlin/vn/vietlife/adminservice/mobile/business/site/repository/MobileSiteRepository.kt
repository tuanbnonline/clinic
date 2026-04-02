package vn.vietlife.adminservice.mobile.business.site.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.entity.Site
import vn.vietlife.adminservice.mobile.business.site.dto.response.SearchSiteProjection
import vn.vietlife.core.constant.FixedCategoryCode
import java.util.UUID

@Repository
interface MobileSiteRepository : JpaRepository<Site, UUID> {

    @Query(
        value = """
             SELECT
                site.id AS id,
                site.code AS code,
                site.name AS name,
                site.full_name AS fullName
             FROM system.sys_site site
             LEFT JOIN system.sys_category site_type
               ON site_type.id = site.site_type_id 
             WHERE site.is_deleted = false
             AND site.is_active = true
             AND site_type.code = :siteType
             ORDER BY site.order_num DESC, site.full_name ASC
        """,
        nativeQuery = true
    )
    fun search(
        pageable: Pageable,
        siteType: String = FixedCategoryCode.SATELLITE_CLINIC.code
    ): Page<SearchSiteProjection>

}