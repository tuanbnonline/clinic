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
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MenuDTO(m, mg, pm, p) FROM Menu m
            LEFT JOIN MenuGroup mg ON m.menuGroupId = mg.id AND mg.isDeleted = false AND mg.isActive = true 
            LEFT JOIN Menu pm ON m.parentId = pm.id AND pm.isDeleted = false AND pm.isActive = true 
            LEFT JOIN Permission p ON m.permissionId = p.id AND p.isDeleted = false AND p.isActive = true 
        WHERE function('unaccent', m.code) ILIKE concat('%',function('unaccent', :#{#searchModel.code}),'%')
            AND function('unaccent', m.name) ILIKE concat('%',function('unaccent', :#{#searchModel.name}),'%')
            AND m.isDeleted = false
        ORDER BY m.menuGroupId ASC, m.orderNum ASC 
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<MenuDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.MenuDTO(m, mg, pm, p) FROM Menu m
            LEFT JOIN MenuGroup mg ON m.menuGroupId = mg.id AND mg.isDeleted = false AND mg.isActive = true 
            LEFT JOIN Menu pm ON m.parentId = pm.id AND pm.isDeleted = false AND pm.isActive = true 
            LEFT JOIN Permission p ON m.permissionId = p.id AND p.isDeleted = false AND p.isActive = true 
        WHERE m.isDeleted = false AND m.isActive = true
        ORDER BY m.menuGroupId ASC, m.parentId ASC, m.orderNum ASC
    """
    )
    fun findAllActive(): List<MenuDTO>
}