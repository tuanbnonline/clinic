package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO
import vn.vietlife.adminservice.business.category.entity.Department

@Repository
interface DepartmentRepository : ICategoryRepository<Department> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO(
            d,s.fullName, c1.name, c2.name, d2.name,'manager'    
        )
        from Department d
            left join Site s on s.id = d.siteId and s.isDeleted = false and s.isActive = true
            left join Category c1 on c1.id = d.blockId and c1.isActive = true and c1.isDeleted = false
            left join Category c2 on c2.id = d.typeId and c2.isActive = true and c2.isDeleted = false 
            left join Department d2 on d.parentId = d2.id and d2.isActive = true and d2.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(d.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(d.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and d.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<DepartmentDTO>
}