package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.MenuDTO
import vn.vietlife.adminservice.business.category.entity.Menu


interface MenuRepository : ICategoryHasCodeRepository<Menu> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MenuDTO(m, mg, pm, r) FROM Menu m
            LEFT JOIN MenuGroup mg ON m.menuGroupId = mg.id AND mg.isDeleted = false AND mg.isActive = true 
            LEFT JOIN Menu pm ON m.parentId = pm.id AND pm.isDeleted = false AND pm.isActive = true 
            LEFT JOIN Resource r ON m.resourceId = r.id AND r.isDeleted = false AND r.isActive = true
        WHERE m.code ILIKE concat('%',lower(:#{#searchModel.code}),'%')
            AND m.name ILIKE concat('%',lower(:#{#searchModel.name}),'%')
            AND m.isDeleted = false
        ORDER BY mg.orderNum ASC, m.orderNum ASC 
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MenuDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MenuDTO(m, mg, pm, null) FROM Menu m
            LEFT JOIN MenuGroup mg ON m.menuGroupId = mg.id AND mg.isDeleted = false AND mg.isActive = true 
            LEFT JOIN Menu pm ON m.parentId = pm.id AND pm.isDeleted = false AND pm.isActive = true
        WHERE m.isDeleted = false AND m.isActive = true
        ORDER BY mg.orderNum ASC, m.orderNum ASC 
    """
    )
    fun findAllActive(): List<MenuDTO>
}