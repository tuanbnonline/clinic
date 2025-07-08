package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.request.SearchEmployeeRequestDTO
import vn.vietlife.adminservice.business.category.dto.response.EmployeeDTO
import vn.vietlife.adminservice.business.category.dto.response.EmployeeProjection
import vn.vietlife.adminservice.business.category.entity.Employee
import vn.vietlife.core.constant.user.UserStatus

@Repository
interface EmployeeRepository : ICategoryHasCodeRepository<Employee> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.EmployeeDTO(
            e,c1.name,s.name,p.name,c2.name,c3.name,c4.name,c5.name
        ) 
        from Employee e
            left join Category c1 on e.genderId = c1.id and c1.isActive = true and c1.isDeleted = false
            left join Site s on e.siteId = s.id and s.isActive = true and s.isDeleted = false
            left join Department p on e.departmentId = p.id and p.isActive=true and p.isDeleted = false
            left join Category c2 on e.positionId = c2.id and c2.isActive=true and c2.isDeleted = false
            left join Category c3 on e.educationLevelId = c3.id and c3.isActive=true and c3.isDeleted = false
            left join Category c4 on e.hrGroupId = c4.id and c4.isActive=true and c4.isDeleted = false
            left join Category c5 on e.hrStatusId = c5.id and c5.isActive=true and c5.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(e.fullName) like concat('%',lower(:#{#searchModel.fullName}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(e.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and e.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<EmployeeDTO>


    @Query(
        """
        select e.*,u.id as userId
        from system.sys_employee e
            left join system.sys_category c1 on c1.id = e.hr_group_id and c1.is_active = true and c1.is_deleted = false
            left join system.sys_user u on e.id = u.employee_id and u.status= cast(:userStatus as system.user_status) and u.is_deleted = false
        where (coalesce(:#{#search.fullName},null) is null or lower(e.full_name) like concat('%',lower(:#{#search.fullName}),'%'))
        and (coalesce(:#{#search.isActive},null) is null or e.is_active=:#{#search.isActive})
        and (coalesce(:#{#search.hrGroupCode},null) is null or c1.code=:#{#search.hrGroupCode})
        and e.is_deleted = false
    """, nativeQuery = true
    )
    fun search(
        search: SearchEmployeeRequestDTO,
        pageable: Pageable,
        userStatus: String = UserStatus.ACTIVE.name
    ): Page<EmployeeProjection>
}