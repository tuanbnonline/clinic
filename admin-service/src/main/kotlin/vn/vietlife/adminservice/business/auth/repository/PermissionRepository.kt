package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import vn.vietlife.adminservice.business.auth.dto.response.PermissionDTO
import vn.vietlife.adminservice.business.auth.entity.Permission
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryHasCodeRepository
import java.util.*

interface PermissionRepository : ICategoryHasCodeRepository<Permission> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.PermissionDTO(p, a, r) FROM Permission p
            LEFT JOIN Action a ON p.actionId = a.id AND a.isDeleted = false AND a.isActive = true 
            LEFT JOIN Resource r ON p.resourceId = r.id AND r.isActive = true
        WHERE p.code ILIKE concat('%',lower(:#{#searchModel.code}),'%')
            AND p.name ILIKE concat('%',lower(:#{#searchModel.name}),'%')
            AND (
                :#{#searchModel.resourceId} IS NULL 
                OR r.id = :#{#searchModel.resourceId}
            )
            AND p.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<PermissionDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.PermissionDTO(p, a, r) FROM Permission p
            LEFT JOIN Action a ON p.actionId = a.id AND a.isDeleted = false AND a.isActive = true 
            LEFT JOIN Resource r ON p.resourceId = r.id AND r.isActive = true
        WHERE p.isDeleted = false AND p.isActive = true
    """
    )
    fun findAllActive(): List<PermissionDTO>
    
    @Query(
        """
        SELECT p FROM Permission p
        WHERE p.resourceId = :resourceId 
            AND p.isDeleted = false 
            AND p.isActive = true
    """
    )
    fun findByResourceIdAndIsDeletedFalseAndIsActiveTrue(resourceId: UUID): List<Permission>
}