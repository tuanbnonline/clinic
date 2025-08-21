package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.auth.dto.response.PermissionDTO
import vn.vietlife.adminservice.business.auth.entity.Permission
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryHasCodeRepository

interface PermissionRepository : ICategoryHasCodeRepository<Permission> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.PermissionDTO(p, a, r) FROM Permission p
            LEFT JOIN Action a ON p.actionId = a.id AND a.isDeleted = false AND a.isActive = true 
            LEFT JOIN Resource r ON p.resourceId = r.id AND r.isDeleted = false AND r.isActive = true
        WHERE function('unaccent', p.code) ILIKE concat('%',lower(function('unaccent', :#{#searchModel.code})),'%')
            AND function('unaccent', p.name) ILIKE concat('%',lower(function('unaccent', :#{#searchModel.name})),'%')
            AND p.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PermissionDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.PermissionDTO(p, a, r) FROM Permission p
            LEFT JOIN Action a ON p.actionId = a.id AND a.isDeleted = false AND a.isActive = true 
            LEFT JOIN Resource r ON p.resourceId = r.id AND r.isDeleted = false AND r.isActive = true
        WHERE p.isDeleted = false AND r.isActive = true
    """
    )
    fun findAllActive(): List<PermissionDTO>
}