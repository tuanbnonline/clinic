package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchDepartmentRequest
import vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO
import vn.vietlife.adminservice.business.category.entity.Department
import vn.vietlife.core.constant.CategoryGroupCode
import vn.vietlife.core.constant.user.UserStatus
import java.util.*

@Repository
interface DepartmentRepository : ICategoryHasCodeRepository<Department> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO(
            d, s.name, c1.name, c2.name, d2.name, e.fullName    
        )
        from Department d
            left join Site s on s.id = d.siteId and s.isDeleted = false and s.isActive = true
            left join Category c1 on c1.id = d.blockId and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on c2.id = d.typeId and c2.isActive = true and c2.isDeleted = false 
            left join Department d2 on d.parentId = d2.id and d2.isActive = true and d2.isDeleted = false
            left join Employee e on d.managerId = e.id and e.isActive = true and e.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(d.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(d.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and d.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<DepartmentDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO(
            d, s.name, c1.name, c2.name, d2.name, e.fullName    
        )
        from Department d
            left join Site s on s.id = d.siteId and s.isDeleted = false and s.isActive = true
            left join Category c1 on c1.id = d.blockId and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on c2.id = d.typeId and c2.isActive = true and c2.isDeleted = false 
            left join Department d2 on d.parentId = d2.id and d2.isActive = true and d2.isDeleted = false
            left join Employee e on d.managerId = e.id and e.isActive = true and e.isDeleted = false
        where d.siteId = :siteId and d.isDeleted = false and d.isActive = true
    """
    )
    fun findBySite(siteId: UUID): List<DepartmentDTO>

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO(
            d, s.name, c1.name, c2.name, d2.name, e.fullName    
        )
        from Department d
            left join Site s on s.id = d.siteId and s.isDeleted = false and s.isActive = true
            left join Category c1 on c1.id = d.blockId and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on c2.id = d.typeId and c2.isActive = true and c2.isDeleted = false 
            left join Department d2 on d.parentId = d2.id and d2.isActive = true and d2.isDeleted = false
            left join Employee e on d.managerId = e.id and e.isActive = true and e.isDeleted = false
        where d.parentId = :parentId and d.isDeleted = false and d.isActive = true
    """
    )
    fun findByParent(parentId: UUID): List<DepartmentDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.BaseCategory(d, s)
        FROM Department d
            JOIN Site s ON d.siteId = s.id AND s.isActive = TRUE AND s.isDeleted = FALSE 
        WHERE d.isDeleted = FALSE
    """
    )
    fun findByActiveSite(): List<BaseCategory>

    @Query(
        """
        SELECT DISTINCT new vn.vietlife.adminservice.business.category.dto.BaseCategory(d)
        FROM Department d
            JOIN Site s ON d.siteId = s.id AND s.isActive = TRUE AND s.isDeleted = FALSE 
            JOIN UserDept ud ON d.id = ud.deptId
            JOIN User u ON ud.userId = u.id AND u.status = :status
        WHERE d.isDeleted = FALSE AND d.isActive = TRUE AND s.id = :siteId AND u.id = :userId
    """
    )
    fun findSiteUserDepartment(siteId: UUID, userId: UUID, status: UserStatus = UserStatus.ACTIVE): List<BaseCategory>

    @Query(
        """
        SELECT DISTINCT new vn.vietlife.adminservice.business.category.dto.BaseCategory(d)
        FROM Department d
            JOIN Site s ON d.siteId = s.id AND s.isActive = TRUE AND s.isDeleted = FALSE 
            JOIN UserDept ud ON d.id = ud.deptId
            JOIN User u ON ud.userId = u.id AND u.status = :status
            JOIN Category c ON d.typeId = c.id AND c.isActive = TRUE AND s.isDeleted = FALSE
        WHERE d.isDeleted = FALSE AND d.isActive = TRUE AND s.id = :siteId AND u.id = :userId AND c.code IN :typeCodes
    """
    )
    fun findServiceDepartmentBySiteUser(siteId: UUID, userId: UUID, status: UserStatus = UserStatus.ACTIVE, typeCodes: List<String>): List<BaseCategory>

    @Query(
        """
        select d
        from Department d
            left join Category type on d.typeId = type.id and type.isDeleted = false and type.isActive = true
            left join ServiceDept sd on sd.deptId = d.id and sd.isActive = true and sd.isDeleted = false
        where d.isDeleted = false and d.isActive = true
        and (coalesce(:#{#search.typeId},null) is null or d.typeId = :#{#search.typeId})
        and (coalesce(:#{#search.typeCode},null) is null or type.code = :#{#search.typeCode})
        and (coalesce(:#{#search.siteId},null) is null or d.siteId = :#{#search.siteId})
        and (coalesce(:#{#search.serviceId},null) is null or sd.serviceId = :#{#search.serviceId})
        order by d.orderNum
    """
    )
    fun search(search: SearchDepartmentRequest, pageable: Pageable): Page<Department>

    @Query(
        """
        select d
        from Department d
            left join Category type on d.typeId = type.id and type.isActive = true and type.isDeleted = false
            left join GroupCategory group on type.groupId = group.id and group.isActive = true and group.isDeleted = false
        where d.isDeleted = false and d.isActive = true and group.code =:groupCode and (
            type.code in :typeCodes
        )
    """
    )
    fun searchDepartmentsByTypeCodesAndSiteId(
        typeCodes: List<String>,
        siteId: UUID,
        groupCode: String = CategoryGroupCode.DEPT_TYPE.code,
    ): List<Department>
}