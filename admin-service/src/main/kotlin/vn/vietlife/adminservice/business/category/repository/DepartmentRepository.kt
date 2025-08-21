package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO
import vn.vietlife.adminservice.business.category.entity.Department
import java.util.*

@Repository
interface DepartmentRepository : ICategoryHasCodeRepository<Department> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO(
            d, s.name, c1.name, c2.name, d2.name, e.fullName    
        )
        FROM Department d
            LEFT JOIN Site s ON s.id = d.siteId AND s.isDeleted = false AND s.isActive = true
            LEFT JOIN Category c1 ON c1.id = d.blockId AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON c2.id = d.typeId AND c2.isActive = true AND c2.isDeleted = false 
            LEFT JOIN Department d2 ON d.parentId = d2.id AND d2.isActive = true AND d2.isDeleted = false
            LEFT JOIN Employee e ON d.managerId = e.id AND e.isActive = true AND e.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', d.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', d.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND d.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<DepartmentDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO(
            d, s.name, c1.name, c2.name, d2.name, e.fullName    
        )
        FROM Department d
            LEFT JOIN Site s ON s.id = d.siteId AND s.isDeleted = false AND s.isActive = true
            LEFT JOIN Category c1 ON c1.id = d.blockId AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON c2.id = d.typeId AND c2.isActive = true AND c2.isDeleted = false 
            LEFT JOIN Department d2 ON d.parentId = d2.id AND d2.isActive = true AND d2.isDeleted = false
            LEFT JOIN Employee e ON d.managerId = e.id AND e.isActive = true AND e.isDeleted = false
        WHERE d.siteId = :siteId AND d.isDeleted = false AND d.isActive = true
    """
    )
    fun findBySite(siteId: UUID): List<DepartmentDTO>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.DepartmentDTO(
            d, s.name, c1.name, c2.name, d2.name, e.fullName    
        )
        FROM Department d
            LEFT JOIN Site s ON s.id = d.siteId AND s.isDeleted = false AND s.isActive = true
            LEFT JOIN Category c1 ON c1.id = d.blockId AND c1.isActive = true AND c1.isDeleted = false
            LEFT JOIN Category c2 ON c2.id = d.typeId AND c2.isActive = true AND c2.isDeleted = false 
            LEFT JOIN Department d2 ON d.parentId = d2.id AND d2.isActive = true AND d2.isDeleted = false
            LEFT JOIN Employee e ON d.managerId = e.id AND e.isActive = true AND e.isDeleted = false
        WHERE d.parentId = :parentId AND d.isDeleted = false AND d.isActive = true
    """
    )
    fun findByParent(parentId: UUID): List<DepartmentDTO>
}