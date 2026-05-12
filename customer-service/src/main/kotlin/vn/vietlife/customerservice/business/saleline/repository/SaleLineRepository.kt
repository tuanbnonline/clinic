package vn.vietlife.customerservice.business.saleline.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.customerservice.business.saleline.dto.projection.EmployeeProjection
import vn.vietlife.customerservice.business.saleline.dto.projection.SaleLineProjection
import vn.vietlife.customerservice.business.saleline.dto.request.SearchSaleLineRequest
import vn.vietlife.customerservice.business.saleline.dto.request.SearchViewEmployeeRequest
import vn.vietlife.customerservice.business.saleline.entity.SaleLine
import java.time.LocalDateTime
import java.util.UUID

interface SaleLineRepository : JpaRepository<SaleLine, UUID> {


    @Query(
        """
    SELECT COUNT(*)
    FROM hms.sale_line sl
    WHERE sl.is_deleted = false
      AND sl.type = :type
      AND sl.level = :level
      AND sl.employee_id = :employeeId
      AND (coalesce(:id, null) is null or sl.id != :id)
    """,
        nativeQuery = true
    )
    fun countDuplicateByCreateSaleLineRequest(
        @Param("type") type: UUID?,
        @Param("level") level: UUID?,
        @Param("employeeId") employeeId: UUID?,
        @Param("id") id: UUID? = null,
    ): Long

    @Query(
        """
    SELECT COUNT(*)
    FROM hms.sale_line sl
    WHERE sl.is_deleted = false
      AND sl.type = :type
      AND sl.level != :level
      AND sl.employee_id = :employeeId
      AND (coalesce(:id, null) is null or sl.id != :id)
    """,
        nativeQuery = true
    )
    fun countCheckLevelByCreateSaleLineRequest(
        @Param("type") type: UUID?,
        @Param("level") level: UUID?,
        @Param("employeeId") employeeId: UUID?,
        @Param("id") id: UUID? = null,
    ): Long


    @Query(
        """
        select
            sale_line.id,
            sale_line.employee_id employeeId,
            category.name saleLineType,
            sale_line_level.level saleLineLevel,
            employee.code employeeCode,
            employee.full_name employeeFullName,
            category_position.name positionName,
            sys_department.name departmentName,
            manager.full_name managerFullName,
            case
                when sale_line.is_active = true then 'Đang hoạt động'
                else 'Ngừng hoạt động'
            end as activeStatus,
            sale_line.is_active isActive,
            category.id saleLineTypeId,
            sale_line_level.id saleLineLevelId
        
        from hms.sale_line
        left join hms.sale_line_level
            on sale_line_level.id = sale_line.level
               and sale_line_level.is_active = true
               and sale_line_level.is_deleted = false
        left join system.sys_category category
            on category.id = sale_line.type
               and category.is_active = true
               and category.is_deleted = false
        left join system.sys_group_category group_category
            on group_category.id = category.group_id AND group_category.code = 'SALE_LINE'
               and group_category.is_active = true
               and group_category.is_deleted = false
        left join system.sys_employee employee
            on employee.id = sale_line.employee_id
               and employee.is_active = true
               and employee.is_deleted = false
        left join system.sys_category category_position
            on category_position.id = employee.position_id
               and category_position.is_active = true
               and category_position.is_deleted = false
        left join system.sys_department
            on sys_department.id = employee.department_id
               and sys_department.is_active = true
               and sys_department.is_deleted = false
        left join system.sys_employee manager
            on manager.id = sale_line.manager_id
               and manager.is_active = true
               and manager.is_deleted = false
        where sale_line.is_deleted = false
            and (coalesce(:#{#search.type}, null) is null or sale_line.type = :#{#search.type})
            and (coalesce(:#{#search.level}, null) is null or sale_line.level = :#{#search.level})
            and (coalesce(:#{#search.employeeFullName},null) is null or unaccent(employee.full_name) ilike concat('%',unaccent(:#{#search.employeeFullName}),'%'))
            and (coalesce(:#{#search.isActive}, null) is null or sale_line.is_active = :#{#search.isActive})
        order by sale_line_level.level asc
    """,
        nativeQuery = true
    )
    fun search(search: SearchSaleLineRequest, pageable: Pageable): Page<SaleLineProjection>

    @Query(
        """
        select
            sale_line.id,
            employee.id employeeId,
            employee.code employeeCode,
            employee.full_name employeeFullName,
            category_position.name positionName,
            sys_department.name departmentName
        
        from hms.sale_line
        left join hms.sale_line_level
            on sale_line_level.id = sale_line.level
               and sale_line_level.is_active = true
               and sale_line_level.is_deleted = false
        left join system.sys_employee employee
            on employee.id = sale_line.employee_id
               and employee.is_active = true
               and employee.is_deleted = false
        left join system.sys_category category_position
            on category_position.id = employee.position_id
               and category_position.is_active = true
               and category_position.is_deleted = false
        left join system.sys_department
            on sys_department.id = employee.department_id
               and sys_department.is_active = true
               and sys_department.is_deleted = false
        where sale_line.is_deleted = false
        and sale_line.manager_id = :managerId
        AND sale_line.type = :type
        AND (coalesce(:#{#search.employeeFullName},null) is null or unaccent(employee.full_name) ilike concat('%',unaccent(:#{#search.employeeFullName}),'%'))
        AND (coalesce(:#{#search.departmentId},null) is null or employee.department_id = :#{#search.departmentId})
    """,
        nativeQuery = true
    )
    fun getListEmployeeWithPaging(@Param("managerId") managerId: UUID?,
                                  @Param("type") type: UUID?,
                                  search: SearchViewEmployeeRequest,
                                  pageable: Pageable,
                     ): Page<EmployeeProjection>


    @Query(
        """
        select
            sale_line.id,
            employee.code employeeCode,
            employee.full_name employeeFullName,
            category_position.name positionName,
            sys_department.name departmentName
        
        from hms.sale_line
        left join hms.sale_line_level
            on sale_line_level.id = sale_line.level
               and sale_line_level.is_active = true
               and sale_line_level.is_deleted = false
        left join system.sys_employee employee
            on employee.id = sale_line.employee_id
               and employee.is_active = true
               and employee.is_deleted = false
        left join system.sys_category category_position
            on category_position.id = employee.position_id
               and category_position.is_active = true
               and category_position.is_deleted = false
        left join system.sys_department
            on sys_department.id = employee.department_id
               and sys_department.is_active = true
               and sys_department.is_deleted = false
        where sale_line.is_active = true
        and sale_line.is_deleted = false
        and sale_line.manager_id = :managerId
    """,
        nativeQuery = true
    )
    fun getListEmployee(@Param("managerId") managerId: UUID?): List<EmployeeProjection>

    fun findByManagerIdAndIsDeleted(
        managerId: UUID?,
        isDeleted: Boolean = false
    ): List<SaleLine>

    fun findByIdAndIsDeleted(
        id: UUID,
        isDeleted: Boolean = false
    ): SaleLine?

    fun findByTypeAndIsDeleted(
        type: UUID?,
        isDeleted: Boolean = false
    ): List<SaleLine>

    @Modifying
    @Query("""
        update SaleLine s
        set s.isDeleted = true,
            s.lastUpdatedBy = :updateBy,
            s.lastUpdatedAt = :updatedAt
        where s.isDeleted = false
              and s.id in (:ids)
    """)
    fun softDelete(ids: List<UUID?>,
                   updateBy: UUID?,
                   updatedAt: LocalDateTime = LocalDateTime.now())


    @Query(
        """
            with recursive cte as (
                select s.*
                from hms.sale_line s
                where s.type = :type
                and s.employee_id = :employeeId
                and s.is_deleted = false
            
                union
            
                select s2.*
                from hms.sale_line s2
                    join cte on s2.manager_id = cte.employee_id
                where s2.type = :type
                and s2.is_deleted = false
            )
            
        select cte.id,
               cte.type,
               cte.level,
               cte.employee_id,
               cte.manager_id,
               cte.is_active,
               cte.is_deleted,
               cte.created_at,
               cte.created_by,
               cte.last_updated_at,
               cte.last_updated_by
        from cte
            left join hms.sale_line_level sll on cte.level = sll.id
    """,
        nativeQuery = true
    )
    fun getAllEmployee(@Param("type") type: UUID?,
                                @Param("employeeId") employeeId: UUID?): List<SaleLine>

    @Query(
        """
            with recursive cte as (
                select s.*
                from hms.sale_line s
                where s.type = :type
                and s.employee_id = :employeeId
                and s.is_deleted = false
            
                union
            
                select s2.*
                from hms.sale_line s2
                    join cte on s2.employee_id = cte.manager_id
                where s2.type = :type
                and s2.is_deleted = false
            )
            
        select cte.id,
               cte.type,
               cte.level,
               cte.employee_id,
               cte.manager_id,
               cte.is_active,
               cte.is_deleted,
               cte.created_at,
               cte.created_by,
               cte.last_updated_at,
               cte.last_updated_by
        from cte
            left join hms.sale_line_level sll on cte.level = sll.id
    """,
        nativeQuery = true
    )
    fun getAllManager(@Param("type") type: UUID?,
                               @Param("employeeId") employeeId: UUID?): List<SaleLine>


    @Query("""
        select s
        from SaleLine s
        where s.type = :type
          and s.employeeId in (:employeeIds)
          and s.isDeleted = false
    """)
    fun findByTypeAndEmployeeIds(
        type: UUID?,
        employeeIds: Set<UUID>
    ): List<SaleLine>

}