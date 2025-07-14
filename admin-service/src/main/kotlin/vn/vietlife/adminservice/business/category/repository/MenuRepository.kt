package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.entity.Menu


interface MenuRepository : ICategoryHasCodeRepository<Menu> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MenuDTO(m, pm, p) FROM Menu m
            LEFT JOIN Menu pm ON m.parentId = pm.id AND pm.isDeleted = false AND pm.isActive = true 
            LEFT JOIN Permission p ON m.permissionId = p.id AND p.isDeleted = false AND p.isActive = true 
        WHERE m.code ILIKE concat('%',lower(:#{#searchModel.code}),'%')
            AND m.name ILIKE concat('%',lower(:#{#searchModel.name}),'%')
            AND m.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<Menu>
}