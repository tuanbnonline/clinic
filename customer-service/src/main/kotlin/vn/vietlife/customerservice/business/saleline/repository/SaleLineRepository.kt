package vn.vietlife.customerservice.business.saleline.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import vn.vietlife.customerservice.business.saleline.dto.projection.ListEmployeeProjection
import vn.vietlife.customerservice.business.saleline.dto.projection.ListSaleLineProjection
import vn.vietlife.customerservice.business.saleline.dto.request.SearchViewEmployeeRequest
import vn.vietlife.customerservice.business.saleline.entity.SaleLine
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
            end as activeStatus
        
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
        order by sale_line_level.level asc
    """,
        nativeQuery = true
    )
    fun search(pageable: Pageable): Page<ListSaleLineProjection>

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
        AND (coalesce(:#{#search.employeeFullName},null) is null or unaccent(employee.full_name) ilike concat('%',unaccent(:#{#search.employeeFullName}),'%'))
        AND (coalesce(:#{#search.departmentId},null) is null or employee.department_id = :#{#search.departmentId})
    """,
        nativeQuery = true
    )
    fun getListEmployeeWithPaging(@Param("managerId") managerId: UUID?,
                                  search: SearchViewEmployeeRequest,
                                  pageable: Pageable,
                     ): Page<ListEmployeeProjection>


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
    fun getListEmployee(@Param("managerId") managerId: UUID?): List<ListEmployeeProjection>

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
        set s.isDeleted = true
        where s.id in (:ids)
    """)
    fun softDelete(ids: List<UUID?>)

}