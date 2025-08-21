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
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServiceDeptDTO(
            sd,s.name,sg.name,sv.name,c1.name,d.name
        )
        FROM ServiceDept sd 
            LEFT JOIN Site s ON sd.siteId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN ServiceGroup sg ON sd.groupServiceId = sg.id AND sg.isActive = true AND sg.isDeleted = false
            LEFT JOIN Service sv ON sd.serviceId = sv.id AND s.isActive = true AND sv.isDeleted = false
            LEFT JOIN Category c1 ON sd.areaId = c1.id AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Department d ON sd.deptId = d.id AND d.isActive = true AND d.isDeleted = false
        WHERE sd.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<ServiceDeptDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.ServiceDeptDTO(
            sd,s.name,sg.name,sv.name,c1.name,d.name
        )
        FROM ServiceDept sd 
            LEFT JOIN Site s ON sd.siteId = s.id AND s.isActive = true AND s.isDeleted = false
            LEFT JOIN ServiceGroup sg ON sd.groupServiceId = sg.id AND sg.isActive = true AND sg.isDeleted = false
            LEFT JOIN Service sv ON sd.serviceId = sv.id AND s.isActive = true AND sv.isDeleted = false
            LEFT JOIN Category c1 ON sd.areaId = c1.id AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Department d ON sd.deptId = d.id AND d.isActive = true AND d.isDeleted = false
        AND sd.isDeleted = false
    """
    )
    fun findAllByDeletedFalse(): List<ServiceDeptDTO>

    fun deleteAllByDeptId(deptId: UUID)
}