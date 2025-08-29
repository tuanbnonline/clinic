package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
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

    fun deleteAllByDeptId(deptId: UUID)
}