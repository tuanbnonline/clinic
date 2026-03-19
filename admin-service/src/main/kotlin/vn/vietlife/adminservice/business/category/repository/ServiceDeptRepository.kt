package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.ServiceGroupDeptSearchRequest
import vn.vietlife.adminservice.business.category.dto.ServiceGroupDeptSearchResponse
import vn.vietlife.adminservice.business.category.dto.response.DepartmentAndDescendantsByServiceProjection
import vn.vietlife.adminservice.business.category.dto.response.ServiceDeptDTO
import vn.vietlife.adminservice.business.category.entity.ServiceDept
import java.util.*

@Repository
interface ServiceDeptRepository : ICategoryRepository<ServiceDept> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceDeptDTO(
            sd,s.name,sg.name,sv.name,c1.name,d.name
        )
        from ServiceDept sd 
            left join Site s on sd.siteId = s.id and s.isActive = true and s.isDeleted = false
            left join ServiceGroup sg on sd.groupServiceId = sg.id and sg.isActive = true and sg.isDeleted = false
            left join Service sv on sd.serviceId = sv.id and s.isActive = true and sv.isDeleted = false
            left join Category c1 on sd.areaId = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Department d on sd.deptId = d.id and d.isActive = true and d.isDeleted = false
        where sd.isDeleted = false
        and (coalesce(:#{#searchModel.siteId},null) is null or sd.siteId =:#{#searchModel.siteId})
        and (coalesce(:#{#searchModel.isActive},null) is null or sd.isActive =:#{#searchModel.isActive})
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceDeptDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.ServiceDeptDTO(
            sd,s.name,sg.name,sv.name,c1.name,d.name
        )
        from ServiceDept sd 
            left join Site s on sd.siteId = s.id and s.isActive = true and s.isDeleted = false
            left join ServiceGroup sg on sd.groupServiceId = sg.id and sg.isActive = true and sg.isDeleted = false
            left join Service sv on sd.serviceId = sv.id and s.isActive = true and sv.isDeleted = false
            left join Category c1 on sd.areaId = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Department d on sd.deptId = d.id and d.isActive = true and d.isDeleted = false
        and sd.isDeleted = false
    """
    )
    fun findAllByDeletedFalse(): List<ServiceDeptDTO>

    @Transactional
    @Modifying
    fun deleteAllByDeptId(deptId: UUID)

    @Query(
        """
        SELECT DISTINCT
            sd.groupServiceId AS serviceGroupId,
            sg.name AS serviceGroupName,
            sg.code AS serviceGroupCode,
            sd.deptId AS deptId
        FROM ServiceDept sd
        LEFT JOIN ServiceGroup sg ON sg.id = sd.groupServiceId AND sg.isDeleted = false AND sg.isActive = true
        LEFT JOIN Category c ON c.id = sg.typeId AND c.isDeleted = false AND c.isActive = true
        WHERE 
             (coalesce(:#{#searchModel.deptId},null) is null or sd.deptId=:#{#searchModel.deptId}) AND sd.isDeleted = false AND sd.isActive = true
             AND (coalesce(:#{#searchModel.serviceTypeCode},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.serviceTypeCode}),'%') ) AND c.isDeleted = false AND c.isActive = true
    """
    )
    fun searchServiceGroupDept(searchModel: ServiceGroupDeptSearchRequest): List<ServiceGroupDeptSearchResponse>

    @Query("""
        SELECT new vn.vietlife.adminservice.business.category.dto.BaseCategory(d)
        FROM Department d
            JOIN ServiceDept sd ON d.id = sd.deptId AND sd.siteId = :siteId
            JOIN Service s ON sd.serviceId = s.id AND s.isDeleted = FALSE AND s.isActive = TRUE AND s.id = :serviceId 
        WHERE d.isDeleted = FALSE AND d.isActive = TRUE
    """)
    fun findDepartmentByService(siteId: UUID, serviceId: UUID): List<BaseCategory>

    @Query(
        """
      select new vn.vietlife.adminservice.business.category.dto.BaseCategory(pd)
       from ServiceDept sd
       join Department d on sd.deptId = d.id and d.isActive = true and d.isDeleted = false
       join Service s on sd.serviceId = s.id and s.isActive = true and s.isDeleted = false
       left join Department pd on d.parentId = pd.id and pd.isActive = TRUE and pd.isDeleted = false
       join Category deptType on pd.typeId = deptType.id and deptType.isDeleted = false and deptType.isActive = true
       where pd.siteId = :siteId 
       and s.id = :serviceId
       and deptType.code = :typeCode
       group by pd.id
    """
    )
    fun findDepartmentTypeByService(siteId: UUID, serviceId: UUID, typeCode: String): List<BaseCategory>

    @Query(
        """
        WITH RECURSIVE path_cte AS
             (SELECT d.*
                from system.sys_service_dept sd
                   join system.sys_department d on sd.dept_id = d.id and d.is_active = true and d.is_deleted = false
                   join system.sys_service s on sd.service_id = s.id and s.is_active = true and s.is_deleted = false
                  where d.site_id = :siteId 
                    and s.id = :serviceId
                UNION ALL
                SELECT d2.*
                FROM system.sys_department d2
                         JOIN path_cte p
                              ON d2.parent_id = p.id and d2.is_active = true and d2.is_deleted = false
                where d2.site_id = :siteId)
            SELECT  id as id,
                    code as code,
                    name as name,
                    order_num as orderNum,
                    site_id as siteId,
                    parent_id as parentId
            FROM path_cte 
            GROUP BY id,code,name,order_num,site_id,parent_id
    """, nativeQuery = true
    )
    fun getDepartmentAndDescendantsByService(
        siteId: UUID,
        serviceId: UUID,
    ): List<DepartmentAndDescendantsByServiceProjection>
}