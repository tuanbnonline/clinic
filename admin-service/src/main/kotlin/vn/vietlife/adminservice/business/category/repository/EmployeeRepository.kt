package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.CollaboratingDoctorProjection
import vn.vietlife.adminservice.business.category.dto.response.EmployeeDTO
import vn.vietlife.adminservice.business.category.dto.response.EmployeeProjection
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.core.constant.user.UserStatus
import java.util.*

@Repository
interface EmployeeRepository : ICategoryHasCodeRepository<Employee> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.EmployeeDTO(
            e,c1.name,s.name,p.name,c2.name,c3.name,c4.name,c5.name
        ) 
        FROM Employee e
            LEFT JOIN Category c1 ON e.genderId = c1.id AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Site s ON e.siteId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN Department p ON e.departmentId = p.id AND p.isActive=true AND p.isDeleted = false
            LEFT JOIN Category c2 ON e.positionId = c2.id AND c2.isActive=true AND c2.isDeleted = false
            LEFT JOIN Category c3 ON e.educationLevelId = c3.id AND c3.isActive=true AND c3.isDeleted = false
            LEFT JOIN Category c4 ON e.hrGroupId = c4.id AND c4.isActive=true AND c4.isDeleted = false
            LEFT JOIN Category c5 ON e.hrStatusId = c5.id AND c5.isActive=true AND c5.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', e.fullName) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.fullName}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', e.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND e.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeeDTO>

    @Query(
        """
        SELECT e.*, u.id AS userId
        FROM system.sys_employee e
            LEFT JOIN system.sys_category c1 ON c1.id = e.hr_group_id AND c1.is_active = true AND c1.is_deleted = false
            LEFT JOIN system.sys_user u ON e.id = u.employee_id AND u.status = CAST(:userStatus AS system.user_status)
        WHERE (COALESCE(:#{#search.fullName}, NULL) IS NULL OR UNACCENT(e.full_name) ILIKE UNACCENT(CONCAT('%', CAST(:#{#search.fullName} AS text), '%')))
        AND (COALESCE(:#{#search.isActive}, NULL) IS NULL OR e.is_active = :#{#search.isActive})
        AND (COALESCE(:#{#search.hrGroupCode}, NULL) IS NULL OR c1.code = :#{#search.hrGroupCode})
        AND (COALESCE(:#{#search.id}, NULL) IS NULL OR e.id = :#{#search.id})
        AND e.is_deleted = false
    """, nativeQuery = true
    )
    fun search(
        search: SearchEmployeeRequestDTO,
        pageable: Pageable,
        userStatus: String = UserStatus.ACTIVE.name
    ): Page<EmployeeProjection>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.EmployeeDTO(
            e, s, d, g, p, el, hg, hs
        ) 
        FROM Employee e
            LEFT JOIN Site s ON e.siteId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN Department d ON e.departmentId = d.id AND d.isActive = true AND d.isDeleted = false
            LEFT JOIN Category g ON e.genderId = g.id AND g.isActive = true AND g.isDeleted = false
            LEFT JOIN Category p ON e.positionId = p.id AND p.isActive = true AND p.isDeleted = false
            LEFT JOIN Category el ON e.educationLevelId = el.id AND el.isActive = true AND el.isDeleted = false
            LEFT JOIN Category hg ON e.hrGroupId = hg.id AND hg.isActive=true AND hg.isDeleted = false
            LEFT JOIN Category hs ON e.hrStatusId = hs.id AND hs.isActive=true AND hs.isDeleted = false
        WHERE e.isDeleted = false AND e.id = :employeeId
    """
    )
    fun findByEmployeeId(employeeId: UUID): EmployeeDTO?

    @Query(
        """
        SELECT e.id               AS employeeId,
               e.code             AS employeeCode,
               e.full_name        AS employeeName,
               e.date_of_birth    AS dateOfBirth,
               e.gender_id        AS genderId,
               c.name             AS genderName,
               e.department_id    AS departmentId,
               d.name             AS departmentName,
               e.site_id          AS siteId,
               s.name             AS siteName,
               e.phone            AS phone,
               e.email_work       AS email,
               e.date_of_work     AS dateOfWork,
               e.end_date_of_work AS endDateOfWork,
               sale.id            AS saleId,
               sale.full_name     AS saleName
        FROM system.sys_employee e
                 JOIN system.sys_category hrGroup
                      ON e.hr_group_id = hrGroup.id AND hrGroup.is_deleted = false AND hrGroup.is_active = true
                 LEFT JOIN system.sys_category c ON e.gender_id = c.id AND c.is_deleted = false AND c.is_active = true
                 LEFT JOIN system.sys_department d ON e.department_id = d.id AND d.is_deleted = false AND d.is_active = true
                 LEFT JOIN system.sys_site s ON e.site_id = s.id AND s.is_deleted = false AND s.is_active = true
                 LEFT JOIN LATERAL (
            SELECT emp.*
            FROM system.sys_employee emp
                     JOIN system.sys_employee_partner_sale eps ON emp.id = eps.employee_id
            WHERE eps.partner_id = e.id
              AND eps.is_deleted = false
              AND eps.is_active = true
            ORDER BY eps.start_date DESC
            LIMIT 1
            ) sale ON true
        WHERE hrGroup.code = :hrGroupCode
          AND e.code ILIKE :code
          AND e.full_name ILIKE :name
          AND e.is_deleted = false
          AND e.is_active = true
    """, nativeQuery = true
    )
    fun findCollaboratingDoctors(
        code: String,
        name: String,
        pageable: Pageable,
        hrGroupCode: String = FixedCategoryCode.HR_GROUP_COLLABORATING_CODE.code,
    ): Page<CollaboratingDoctorProjection>
}