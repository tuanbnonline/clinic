package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.PermissionDTO
import vn.vietlife.adminservice.business.category.entity.Permission

interface PermissionRepository : ICategoryHasCodeRepository<Permission> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.PermissionDTO(p, a, r) FROM Permission p
            LEFT JOIN Action a ON p.actionId = a.id AND a.isDeleted = false AND a.isActive = true 
            LEFT JOIN Resource r ON p.resourceId = r.id AND r.isDeleted = false AND r.isActive = true
        WHERE p.code ILIKE concat('%',lower(:#{#searchModel.code}),'%')
            AND p.name ILIKE concat('%',lower(:#{#searchModel.name}),'%')
            AND p.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PermissionDTO>
}