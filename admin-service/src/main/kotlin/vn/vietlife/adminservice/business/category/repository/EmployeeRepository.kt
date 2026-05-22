package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.DoctorCooperateSearchRequest
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.dto.request.SearchListEmployeeSaleLineRequest
import vn.vietlife.adminservice.business.category.dto.response.*
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.core.constant.FixedCategoryCode
import vn.vietlife.core.constant.user.UserStatus
import java.util.*

@Repository
interface EmployeeRepository : ICategoryHasCodeRepository<Employee>, EmployeeRepositoryCustom {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.EmployeeDTO(
            e,c1.name,s.name,p.name,c2.name,c3.name,c4.name,c5.name,c6.name
        ) 
        from Employee e
            left join Category c1 ON e.genderId = c1.id AND c1.isActive = true AND c1.isDeleted = false
            left join Site s ON e.siteId = s.id AND s.isActive = true AND s.isDeleted = false
            left join Department p ON e.departmentId = p.id AND p.isActive=true AND p.isDeleted = false
            left join Category c2 ON e.positionId = c2.id AND c2.isActive=true AND c2.isDeleted = false
            left join Category c3 ON e.educationLevelId = c3.id AND c3.isActive=true AND c3.isDeleted = false
            left join Category c4 ON e.hrGroupId = c4.id AND c4.isActive=true AND c4.isDeleted = false
            left join Category c5 ON e.hrStatusId = c5.id AND c5.isActive=true AND c5.isDeleted = false
            left join Category c6 ON e.proTitleId = c6.id AND c6.isActive=true AND c6.isDeleted = false
        where (coalesce(:#{#searchModel.fullName},null) is null or unaccent(e.fullName) ilike concat('%',unaccent(:#{#searchModel.fullName}),'%'))
        AND (coalesce(:#{#searchModel.code},null) is null or unaccent(e.code) ilike concat('%',unaccent(:#{#searchModel.code}),'%'))
        AND (coalesce(:#{#searchModel.siteId},null) is null or e.siteId = :#{#searchModel.siteId} )
        AND (coalesce(:#{#searchModel.departmentId},null) is null or e.departmentId = :#{#searchModel.departmentId} )
        AND (coalesce(:#{#searchModel.positionId},null) is null or e.positionId = :#{#searchModel.positionId})
        AND (coalesce(:#{#searchModel.hrGroupId},null) is null or e.hrGroupId = :#{#searchModel.hrGroupId})
        AND (coalesce(:#{#searchModel.hrStatusId},null) is null or e.hrStatusId = :#{#searchModel.hrStatusId})
        AND e.isDeleted = false
        order by e.orderNum
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeeDTO>

    @Query(
        """
        select e.*,u.id as userId,position.name as positionName,proTitle.name as proTitleName
        from system.sys_employee e
            left join system.sys_category c1 on c1.id = e.hr_group_id and c1.is_active = true and c1.is_deleted = false
            left join system.sys_category c2 on c2.id = e.pro_title_id and c2.is_active = true and c2.is_deleted = false
            left join system.sys_category position on position.id = e.position_id and position.is_active = true and position.is_deleted = false
            left join system.sys_category proTitle on proTitle.id = e.pro_title_id and proTitle.is_active = true and proTitle.is_deleted = false
            left join system.sys_user u on e.id = u.employee_id and u.status= cast(:userStatus as system.user_status)
        where (coalesce(:#{#search.fullName},null) is null or unaccent(e.full_name) ilike concat('%',unaccent(:#{#search.fullName}),'%'))
        and (coalesce(:#{#search.isActive},null) is null or e.is_active=:#{#search.isActive})
        and (coalesce(:#{#search.hrGroupCode},null) is null or c1.code=:#{#search.hrGroupCode})
        and (coalesce(:#{#search.proTitleCode},null) is null or c2.code=:#{#search.proTitleCode})
        and (coalesce(:#{#search.id},null) is null or e.id = :#{#search.id})
        and (coalesce(:#{#search.userId},null) is null or u.id = :#{#search.userId})
        and (coalesce(:#{#search.hasUserId},null) is null or u.id is not null = :#{#search.hasUserId})
        and (coalesce(:#{#search.siteId},null) is null or e.site_id = :#{#search.siteId})
        and (coalesce(:#{#search.departmentId},null) is null or e.department_id = :#{#search.departmentId})
        and e.is_deleted = false
    """, nativeQuery = true
    )
    fun search(
        search: SearchEmployeeRequestDTO,
        pageable: Pageable,
        userStatus: String = UserStatus.ACTIVE.name,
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
        value = """
            WITH latest_sale AS (
                SELECT DISTINCT ON (eps.partner_id)
                       eps.partner_id,
                       emp.id,
                       emp.full_name,
                       eps.id AS epsId
                FROM system.sys_employee emp
                         JOIN system.sys_employee_partner_sale eps ON emp.id = eps.employee_id
                WHERE eps.is_deleted = false
                  AND eps.is_active = true
                ORDER BY eps.partner_id, eps.start_date DESC
            ),
            revenue AS (
                SELECT
                    e.id AS employee_id,
            
                    SUM(
                        CASE
                            WHEN exam.doctor_id <> e.id
                             AND register_service.user_service <> e.id
                            THEN fee_detail.fee_total_amount
                            ELSE 0
                        END
                    ) AS assignedRevenue,
            
                    SUM(
                        CASE
                            WHEN exam.doctor_id = e.id
                             AND register_service.user_service = e.id
                            THEN fee_detail.fee_total_amount
                            ELSE 0
                        END
                    ) AS additionalRevenue,
            
                    SUM(
                        CASE
                            WHEN exam.doctor_id = e.id
                              OR register_service.user_service = e.id
                            THEN fee_detail.fee_total_amount
                            ELSE 0
                        END
                    ) AS actualRevenue
            
                FROM system.sys_employee e
                LEFT JOIN hms.register ON register.resource_user = e.id
                LEFT JOIN hms.register_service
                       ON register_service.service_id = register.id
                LEFT JOIN hms.fee_detail
                       ON fee_detail.fee_item_id = register_service.id
                LEFT JOIN hms.exam
                       ON exam.register_id = register.id
            
                WHERE e.is_deleted = false
                  AND e.is_active = true
            
                GROUP BY e.id
            )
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
                   sale.full_name     AS saleName,
                   COALESCE(r.assignedRevenue, 0)   AS assignedRevenue,
                   COALESCE(r.additionalRevenue, 0) AS additionalRevenue,
                   COALESCE(r.actualRevenue, 0)     AS actualRevenue
            FROM system.sys_employee e
                     JOIN system.sys_category hrGroup
                          ON e.hr_group_id = hrGroup.id AND hrGroup.is_deleted = false AND hrGroup.is_active = true
                                     JOIN system.sys_category proTitle
                      ON e.pro_title_id = proTitle.id AND proTitle.is_deleted = false AND proTitle.is_active = true
                     LEFT JOIN system.sys_category c ON e.gender_id = c.id AND c.is_deleted = false AND c.is_active = true
                     LEFT JOIN system.sys_department d ON e.department_id = d.id AND d.is_deleted = false AND d.is_active = true
                     LEFT JOIN system.sys_site s ON e.site_id = s.id AND s.is_deleted = false AND s.is_active = true
                     LEFT JOIN latest_sale sale ON sale.partner_id = e.id
                     LEFT JOIN revenue r ON r.employee_id = e.id
            WHERE hrGroup.code = :hrGroupCode
            AND proTitle.code = :proTitleCode
              AND (:code = '%' OR e.code ILIKE :code)
              AND (:name = '%' OR e.full_name ILIKE :name)
              AND e.is_deleted = false
              AND e.is_active = true
            AND (:hasAllowedIds = FALSE OR sale.epsId IN :allowIds)
    """, countQuery = """
        WITH latest_sale AS (
            SELECT DISTINCT ON (eps.partner_id)
                   eps.partner_id,
                   emp.id,
                    eps.id AS epsId
            FROM system.sys_employee emp
                     JOIN system.sys_employee_partner_sale eps ON emp.id = eps.employee_id
            WHERE eps.is_deleted = false
              AND eps.is_active = true
            ORDER BY eps.partner_id, eps.start_date DESC
        ),
        revenue AS (
                SELECT
                    e.id AS employee_id,
            
                    SUM(
                        CASE
                            WHEN exam.doctor_id <> e.id
                             AND register_service.user_service <> e.id
                            THEN fee_detail.fee_total_amount
                            ELSE 0
                        END
                    ) AS assignedRevenue,
            
                    SUM(
                        CASE
                            WHEN exam.doctor_id = e.id
                             AND register_service.user_service = e.id
                            THEN fee_detail.fee_total_amount
                            ELSE 0
                        END
                    ) AS additionalRevenue,
            
                    SUM(
                        CASE
                            WHEN exam.doctor_id = e.id
                              OR register_service.user_service = e.id
                            THEN fee_detail.fee_total_amount
                            ELSE 0
                        END
                    ) AS actualRevenue
            
                FROM system.sys_employee e
                LEFT JOIN hms.register ON register.resource_user = e.id
                LEFT JOIN hms.register_service
                       ON register_service.service_id = register.id
                LEFT JOIN hms.fee_detail
                       ON fee_detail.fee_item_id = register_service.id
                LEFT JOIN hms.exam
                       ON exam.register_id = register.id
            
                WHERE e.is_deleted = false
                  AND e.is_active = true
            
                GROUP BY e.id
        )
        SELECT COUNT(e.id)
        FROM system.sys_employee e
                 JOIN system.sys_category hrGroup
                      ON e.hr_group_id = hrGroup.id AND hrGroup.is_deleted = false AND hrGroup.is_active = true
                 JOIN system.sys_category proTitle
                      ON e.pro_title_id = proTitle.id AND proTitle.is_deleted = false AND proTitle.is_active = true
                 LEFT JOIN system.sys_category c ON e.gender_id = c.id AND c.is_deleted = false AND c.is_active = true
                 LEFT JOIN system.sys_department d ON e.department_id = d.id AND d.is_deleted = false AND d.is_active = true
                 LEFT JOIN system.sys_site s ON e.site_id = s.id AND s.is_deleted = false AND s.is_active = true
                 LEFT JOIN latest_sale sale ON sale.partner_id = e.id
                 LEFT JOIN revenue r ON r.employee_id = e.id
        WHERE hrGroup.code = :hrGroupCode
            AND proTitle.code = :proTitleCode
          AND (:code = '%' OR e.code ILIKE :code)
          AND (:name = '%' OR e.full_name ILIKE :name)
          AND e.is_deleted = false
          AND e.is_active = true
          AND (:hasAllowedIds = FALSE OR sale.epsId IN :allowIds)
    """, nativeQuery = true
    )
    fun findCollaboratingDoctors(
        code: String,
        name: String,
        hasAllowedIds: Boolean,
        allowIds: List<UUID>,
        pageable: Pageable,
        hrGroupCode: String = FixedCategoryCode.HR_GROUP_COLLABORATING_CODE.code,
        proTitleCode: String = FixedCategoryCode.EMPLOYEE_DOCTOR_TITLE_CODE.code,
        userStatus: String = UserStatus.ACTIVE.name
    ): Page<CollaboratingDoctorProjection>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.BaseCategory(e) 
        FROM Employee e
            JOIN Category pt ON e.proTitleId = pt.id AND pt.isActive = true AND pt.isDeleted = false AND pt.code = :doctorTitleCode
        WHERE e.isDeleted = false AND e.isActive = true
    """
    )
    fun findDoctors(doctorTitleCode: String): List<BaseCategory>

    @Query(
        """
            SELECT e.id               AS employeeId,
                   e.code             AS employeeCode,
                   e.full_name        AS employeeName,
                   e.date_of_birth    AS dateOfBirth,
                   e.gender_id        AS genderId,
                   e.department_id    AS departmentId,
                   e.site_id          AS siteId,
                   e.phone            AS phone,
                   e.email_work       AS email,
                   e.date_of_work     AS dateOfWork,
                   e.end_date_of_work AS endDateOfWork,
                   string_agg(distinct specCate.name,', ')      AS speciality,
                   string_agg(distinct edu.name,', ')           as educationLevel,
                   string_agg(distinct facility.name,', ') as orgName,
                   string_agg(distinct specPartner.name,', ') as specPartnerName,
                   string_agg(distinct e2.full_name,', ') as saleEmployeeName
            FROM system.sys_employee e
                     LEFT JOIN system.sys_employee_specialty spec
                          ON e.id = spec.employee_id
                     LEFT JOIN system.sys_category specCate on spec.specialty_id = specCate.id and specCate.is_deleted = false and specCate.is_active = true
                     LEFT JOIN system.sys_category edu ON e.education_level_id = edu.id AND edu.is_deleted = false AND edu.is_active = true
                     LEFT JOIN system.sys_employee_partner_org org
                            ON org.partner_id = e.id and org.is_deleted = false
                     LEFT JOIN system.sys_business_partner facility on org.org_id = facility.id and facility.is_deleted = false
                     LEFT JOIN system.sys_specs_partner specPartner on org.spec_id = specPartner.id and specPartner.is_deleted = false
                     LEFT JOIN (
                                SELECT DISTINCT ON (saleE.partner_id)
                                    saleE.partner_id,
                                    saleE.employee_id
                                FROM system.sys_employee_partner_sale saleE
                                WHERE saleE.is_deleted = false
                                  AND saleE.is_active = true
                                ORDER BY saleE.partner_id, saleE.end_date DESC
                            ) saleE ON saleE.partner_id = e.id
                     LEFT JOIN system.sys_employee e2 on e2.id = saleE.employee_id and e2.is_deleted = false and e2.is_active = true 
            WHERE e.id = :id
              AND e.is_deleted = false
              AND e.is_active = true
              group By e.id
    """, nativeQuery = true
    )
    fun findCollaboratingDoctorDetailById(id: UUID): CollaboratingDoctorProjection?

    @Query(
        """
        SELECT e.code       AS account,
            e.id         AS hisID,
            e.full_name  AS name,
            e.position   AS jobTitle
        FROM system.sys_employee e
         LEFT JOIN system.sys_user u ON e.id = u.employee_id
        WHERE e.is_deleted = false
        AND e.is_active = true
        AND (e.position ilike '%XQ%' OR e.position ilike '%CĐHA%')
    """, nativeQuery = true
    )
    fun getListUserToPacs(): List<UserInfo>


    fun existsByDepartmentIdAndIsActiveAndIsDeleted(
        departmentId: UUID,
        isActive: Boolean = true,
        isDeleted: Boolean = false,
    ): Boolean

    @Query(
        """
        select e.*, u.id as userId
from system.sys_employee e
         join system.sys_user u on e.id = u.employee_id
where e.is_deleted = false
  and e.is_active = true
  and exists (select 1
              from system.sys_user_dept ud
              where ud.user_id = u.id
                and ud.site_id = :siteId)
order by e.name asc
    """, nativeQuery = true
    )
    fun getBySiteIdLogin(siteId: UUID): List<EmployeeProjection>

    @Query(
        """
        SELECT      e.id               AS id,
                      e.id               AS employeeId,
                   e.code             AS employeeCode,
                   e.full_name        AS employeeName,
                   e.date_of_birth    AS dateOfBirth,
                   e.gender_id        AS genderId,
                   e.department_id    AS departmentId,
                   e.site_id          AS siteId,
                   e.phone            AS phone,
                   e.email_work       AS email,
                   e.date_of_work     AS dateOfWork,
                   e.end_date_of_work AS endDateOfWork,
                   string_agg(distinct specCate.name,', ')      AS speciality,
                   string_agg(distinct edu.name,', ')           as educationLevel,
                   string_agg(distinct facility.name,', ') as orgName,
                   string_agg(distinct specPartner.name,', ') as specPartnerName
            FROM system.sys_employee e
                      JOIN system.sys_category hrGroup
                          ON e.hr_group_id = hrGroup.id AND hrGroup.is_deleted = false AND hrGroup.is_active = true and hrGroup.code = :hrGroupCode
                     JOIN system.sys_category proTitle ON e.pro_title_id = proTitle.id AND proTitle.is_deleted = false AND proTitle.is_active = true and proTitle.code = :proTitleCode
                     LEFT JOIN system.sys_employee_specialty spec
                          ON e.id = spec.employee_id
                     LEFT JOIN system.sys_category specCate on spec.specialty_id = specCate.id and specCate.is_deleted = false and specCate.is_active = true
                     LEFT JOIN system.sys_category edu ON e.education_level_id = edu.id AND edu.is_deleted = false AND edu.is_active = true
                     LEFT JOIN system.sys_employee_partner_org org
                            ON org.partner_id = e.id and org.is_deleted = false
                     LEFT JOIN system.sys_business_partner facility on org.org_id = facility.id and facility.is_deleted = false
                     LEFT JOIN system.sys_specs_partner specPartner on org.spec_id = specPartner.id and specPartner.is_deleted = false
            where (coalesce(:#{#search.fullName},null) is null or unaccent(e.full_name) ilike concat('%',unaccent(:#{#search.fullName}),'%'))
            and (coalesce(:#{#search.isActive},null) is null or e.is_active=:#{#search.isActive})
            and (coalesce(:#{#search.id},null) is null or e.id = :#{#search.id})
            and (coalesce(:#{#search.siteId},null) is null or e.site_id = :#{#search.siteId})
            and (coalesce(:#{#search.departmentId},null) is null or e.department_id = :#{#search.departmentId})
            group by e.id
    """, nativeQuery = true
    )
    fun getEmployeeCollaboratingDoctor(
        search: SearchEmployeeRequestDTO, pageable: Pageable,
        hrGroupCode: String = FixedCategoryCode.HR_GROUP_COLLABORATING_CODE.code,
        proTitleCode: String = FixedCategoryCode.EMPLOYEE_DOCTOR_TITLE_CODE.code,
    ): Page<CollaboratingDoctorProjection>

    @Query(
        """
        SELECT
            e.id AS id,
            e.code AS code,
            e.name AS name,
            e.description AS description,
            e.is_active AS isActive,
            e.order_num AS orderNum,
        
            e.full_name AS fullName,
        
            e.gender_id AS genderId,
            c1.name AS genderName,
        
            e.date_of_birth AS dateOfBirth,
        
            e.site_id AS siteId,
            s.name AS siteName,
        
            e.department_id AS departmentId,
            p.name AS departmentName,
        
            e.position_id AS positionId,
            c2.name AS positionName,
        
            e.pro_title_id AS proTitleId,
            c6.name AS proTitleName,
        
            e.education_level_id AS educationLevelId,
            c3.name AS educationLevelName,
        
            e.phone AS phone,
            e.email_personal AS emailPersonal,
            e.email_work AS emailWork,
        
            e.date_of_work AS dateOfWork,
            e.end_date_of_work AS endDateOfWork,
        
            e.hr_group_id AS hrGroupId,
            c4.name AS hrGroupName,
        
            e.hr_status_id AS hrStatusId,
            c5.name AS hrStatusName
        
            FROM system.sys_employee e
            LEFT JOIN system.sys_category c1 ON e.gender_id = c1.id AND c1.is_active = true AND c1.is_deleted = false
            LEFT JOIN system.sys_site s ON e.site_id = s.id AND s.is_active = true AND s.is_deleted = false
            LEFT JOIN system.sys_department p ON e.department_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN system.sys_category c2 ON e.position_id = c2.id AND c2.is_active = true AND c2.is_deleted = false
            LEFT JOIN system.sys_category c3 ON e.education_level_id = c3.id AND c3.is_active = true AND c3.is_deleted = false
            LEFT JOIN system.sys_category c4 ON e.hr_group_id = c4.id AND c4.is_active = true AND c4.is_deleted = false
            LEFT JOIN system.sys_category c5 ON e.hr_status_id = c5.id AND c5.is_active = true AND c5.is_deleted = false
            LEFT JOIN system.sys_category c6 ON e.pro_title_id = c6.id AND c6.is_active = true AND c6.is_deleted = false
            
            WHERE e.is_deleted = false

            AND (coalesce(:#{#searchModel.fullName},null) is null or unaccent(e.full_name) ilike concat('%',unaccent(:#{#searchModel.fullName}),'%'))
            AND (coalesce(:#{#searchModel.code},null) is null or unaccent(e.code) ilike concat('%',unaccent(:#{#searchModel.code}),'%'))
            AND (coalesce(:#{#searchModel.siteId},null) is null or e.site_id = :#{#searchModel.siteId} )
            AND (coalesce(:#{#searchModel.departmentId},null) is null or e.department_id = :#{#searchModel.departmentId} )
            AND (coalesce(:#{#searchModel.positionId},null) is null or e.position_id = :#{#searchModel.positionId})
            AND (coalesce(:#{#searchModel.hrGroupId},null) is null or e.hr_group_id = :#{#searchModel.hrGroupId})
            AND (coalesce(:#{#searchModel.hrStatusId},null) is null or e.hr_status_id = :#{#searchModel.hrStatusId})
            order by e.order_num
    """,
        countQuery = """
        SELECT
            COUNT(*)
            FROM system.sys_employee e
            LEFT JOIN system.sys_category c1 ON e.gender_id = c1.id AND c1.is_active = true AND c1.is_deleted = false
            LEFT JOIN system.sys_site s ON e.site_id = s.id AND s.is_active = true AND s.is_deleted = false
            LEFT JOIN system.sys_department p ON e.department_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN system.sys_category c2 ON e.position_id = c2.id AND c2.is_active = true AND c2.is_deleted = false
            LEFT JOIN system.sys_category c3 ON e.education_level_id = c3.id AND c3.is_active = true AND c3.is_deleted = false
            LEFT JOIN system.sys_category c4 ON e.hr_group_id = c4.id AND c4.is_active = true AND c4.is_deleted = false
            LEFT JOIN system.sys_category c5 ON e.hr_status_id = c5.id AND c5.is_active = true AND c5.is_deleted = false
            LEFT JOIN system.sys_category c6 ON e.pro_title_id = c6.id AND c6.is_active = true AND c6.is_deleted = false
            
            WHERE e.is_deleted = false

            AND (coalesce(:#{#searchModel.fullName},null) is null or unaccent(e.full_name) ilike concat('%',unaccent(:#{#searchModel.fullName}),'%'))
            AND (coalesce(:#{#searchModel.code},null) is null or unaccent(e.code) ilike concat('%',unaccent(:#{#searchModel.code}),'%'))
            AND (coalesce(:#{#searchModel.siteId},null) is null or e.site_id = :#{#searchModel.siteId} )
            AND (coalesce(:#{#searchModel.departmentId},null) is null or e.department_id = :#{#searchModel.departmentId} )
            AND (coalesce(:#{#searchModel.positionId},null) is null or e.position_id = :#{#searchModel.positionId})
            AND (coalesce(:#{#searchModel.hrGroupId},null) is null or e.hr_group_id = :#{#searchModel.hrGroupId})
            AND (coalesce(:#{#searchModel.hrStatusId},null) is null or e.hr_status_id = :#{#searchModel.hrStatusId})
    """,
        nativeQuery = true
    )
    fun searchCommonCustom(
        siteIdLogin: UUID?,
        searchModel: SearchModel,
        pageable: Pageable,
        userStatus: String = UserStatus.ACTIVE.name,
        isSystemAdmin: Boolean? = false
    ): Page<SearchEmployeeProjection>

    @Query(
        """
        SELECT
            e.id AS id,
            e.code AS code,
            e.name AS name,
            e.description AS description,
            e.is_active AS isActive,
            e.order_num AS orderNum,
        
            e.full_name AS fullName,
        
            e.gender_id AS genderId,
            c1.name AS genderName,
        
            e.date_of_birth AS dateOfBirth,
        
            e.site_id AS siteId,
            s.name AS siteName,
        
            e.department_id AS departmentId,
            p.name AS departmentName,
        
            e.position_id AS positionId,
            c2.name AS positionName,
        
            e.pro_title_id AS proTitleId,
            c6.name AS proTitleName,
        
            e.education_level_id AS educationLevelId,
            c3.name AS educationLevelName,
        
            e.phone AS phone,
            e.email_personal AS emailPersonal,
            e.email_work AS emailWork,
        
            e.date_of_work AS dateOfWork,
            e.end_date_of_work AS endDateOfWork,
        
            e.hr_group_id AS hrGroupId,
            c4.name AS hrGroupName,
        
            e.hr_status_id AS hrStatusId,
            c5.name AS hrStatusName
        
            FROM system.sys_employee e
            LEFT JOIN system.sys_category c1 ON e.gender_id = c1.id AND c1.is_active = true AND c1.is_deleted = false
            LEFT JOIN system.sys_site s ON e.site_id = s.id AND s.is_active = true AND s.is_deleted = false
            LEFT JOIN system.sys_department p ON e.department_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN system.sys_category c2 ON e.position_id = c2.id AND c2.is_active = true AND c2.is_deleted = false
            LEFT JOIN system.sys_category c3 ON e.education_level_id = c3.id AND c3.is_active = true AND c3.is_deleted = false
            LEFT JOIN system.sys_category c4 ON e.hr_group_id = c4.id AND c4.is_active = true AND c4.is_deleted = false
            LEFT JOIN system.sys_category c5 ON e.hr_status_id = c5.id AND c5.is_active = true AND c5.is_deleted = false
            LEFT JOIN system.sys_category c6 ON e.pro_title_id = c6.id AND c6.is_active = true AND c6.is_deleted = false
            
            WHERE e.is_deleted = false

            AND (coalesce(:#{#searchModel.employeeFullName},null) is null or unaccent(e.full_name) ilike concat('%',unaccent(:#{#searchModel.employeeFullName}),'%'))
            AND (coalesce(:#{#searchModel.departmentId},null) is null or e.department_id = :#{#searchModel.departmentId})
            AND (
                :#{#searchModel.employeeIds == null || #searchModel.employeeIds.isEmpty()} = true
                OR e.id NOT IN (:#{#searchModel.employeeIds})
            )
            order by e.order_num
    """,
        countQuery = """
        SELECT
            COUNT(*)
            FROM system.sys_employee e
            LEFT JOIN system.sys_category c1 ON e.gender_id = c1.id AND c1.is_active = true AND c1.is_deleted = false
            LEFT JOIN system.sys_site s ON e.site_id = s.id AND s.is_active = true AND s.is_deleted = false
            LEFT JOIN system.sys_department p ON e.department_id = p.id AND p.is_active = true AND p.is_deleted = false
            LEFT JOIN system.sys_category c2 ON e.position_id = c2.id AND c2.is_active = true AND c2.is_deleted = false
            LEFT JOIN system.sys_category c3 ON e.education_level_id = c3.id AND c3.is_active = true AND c3.is_deleted = false
            LEFT JOIN system.sys_category c4 ON e.hr_group_id = c4.id AND c4.is_active = true AND c4.is_deleted = false
            LEFT JOIN system.sys_category c5 ON e.hr_status_id = c5.id AND c5.is_active = true AND c5.is_deleted = false
            LEFT JOIN system.sys_category c6 ON e.pro_title_id = c6.id AND c6.is_active = true AND c6.is_deleted = false
            
            WHERE e.is_deleted = false

            AND (coalesce(:#{#searchModel.employeeFullName},null) is null or unaccent(e.full_name) ilike concat('%',unaccent(:#{#searchModel.employeeFullName}),'%'))
            AND (coalesce(:#{#searchModel.departmentId},null) is null or e.department_id = :#{#searchModel.departmentId})
            AND (
                :#{#searchModel.employeeIds == null || #searchModel.employeeIds.isEmpty()} = true
                OR e.id NOT IN (:#{#searchModel.employeeIds})
            )
    """,
        nativeQuery = true
    )
    fun getListEmployeeBySaleLine(
        searchModel: SearchListEmployeeSaleLineRequest,
        pageable: Pageable,
    ): Page<SearchEmployeeProjection>

    @Query(
        value = """
            SELECT DISTINCT 
                   e.id,
                   e.full_name        employeeName,
                   sys_facility.name   hospitalName
            FROM system.sys_employee e
                    LEFT JOIN system.sys_category hrGroup
                          ON e.hr_group_id = hrGroup.id AND hrGroup.is_deleted = false AND hrGroup.is_active = true
                    LEFT JOIN system.sys_category proTitle
                        ON e.pro_title_id = proTitle.id AND proTitle.is_deleted = false AND proTitle.is_active = true
                    LEFT JOIN system.sys_employee_partner_sale employee_sale on employee_sale.partner_id = e.id
                        AND employee_sale.is_deleted = false AND employee_sale.is_active = true
                    LEFT JOIN system.sys_employee_partner_org employee_org on employee_org.partner_id = employee_sale.partner_id
                        AND employee_org.is_deleted = false AND employee_org.is_active = true
                    LEFT JOIN system.sys_facility on sys_facility.id = employee_org.org_id
                        AND sys_facility.is_deleted = false and sys_facility.is_active = true
            WHERE e.is_deleted = false
              AND e.is_active = true
              AND hrGroup.code = :hrGroupCode
              AND proTitle.code = :proTitleCode
              AND e.id in (:#{#search.partnerIds})
              AND (
                    nullif(trim(:#{#search.doctorName}), '') is null
                    or unaccent(e.full_name)
                        ilike concat('%', unaccent(trim(:#{#search.doctorName})), '%')
                  )
    """, nativeQuery = true
    )
    fun getCollaboratingDoctorsSaleLine(
        search: DoctorCooperateSearchRequest,
        pageable: Pageable,
        hrGroupCode: String = FixedCategoryCode.HR_GROUP_COLLABORATING_CODE.code,
        proTitleCode: String = FixedCategoryCode.EMPLOYEE_DOCTOR_TITLE_CODE.code,
    ): Page<CollaboratingDoctorSaleLineProjection>
}