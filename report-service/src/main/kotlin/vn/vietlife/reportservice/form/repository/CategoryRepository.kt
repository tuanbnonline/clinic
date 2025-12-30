package vn.vietlife.reportservice.form.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.reportservice.form.entity.PrintReportEntity
import vn.vietlife.reportservice.form.payload.projection.EmployeeProjection
import vn.vietlife.reportservice.form.payload.projection.SiteProjection
import java.util.*

@Repository
interface CategoryRepository : JpaRepository<PrintReportEntity, UUID> {
    @Query(
        """
        SELECT s.full_name    AS siteName,
               s.full_add     AS siteAddress,
               s.phone_number AS sitePhone,
               s.website      AS siteWebsite,
               s.email        AS siteEmail,
               s.code         AS siteCode
        FROM system.sys_site s
        WHERE s.id = :siteId
    """, nativeQuery = true
    )
    fun findSiteInfo(siteId: UUID): SiteProjection


    @Query(
        """
        SELECT se.full_name AS employeeName
        FROM system.sys_employee se
        WHERE se.id = :employeeId
        AND se.is_active = true
        AND se.is_deleted = false
    """, nativeQuery = true
    )
    fun getEmployeeById(employeeId: UUID?): List<EmployeeProjection>
}