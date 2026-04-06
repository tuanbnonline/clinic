package vn.vietlife.adminservice.mobile.business.servicecombo.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.protocol.entity.ServiceCombo
import vn.vietlife.adminservice.mobile.business.servicecombo.dto.response.SearchServiceComboProjection
import vn.vietlife.core.constant.FixedCategoryCode
import java.util.UUID

@Repository
interface MobileServiceComboRepository : JpaRepository<ServiceCombo, UUID> {

    @Query(
        value = """
            SELECT service_combo.id,
               service_combo.code,
               service_combo.name
            FROM system.sys_service_combo service_combo
             LEFT JOIN system.sys_site site
               ON site.id = service_combo.site_id
             LEFT JOIN system.sys_category site_type
               ON site_type.id = site.site_type_id
             WHERE service_combo.is_deleted = false
             AND service_combo.is_active = true
             AND site_type.code = :siteType
             ORDER BY service_combo.order_num DESC, service_combo.name ASC
        """,
        nativeQuery = true
    )
    fun search(
        pageable: Pageable,
        siteType: String = FixedCategoryCode.SATELLITE_CLINIC.code
    ): Page<SearchServiceComboProjection>

}