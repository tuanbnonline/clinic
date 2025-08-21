package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.auth.dto.response.RoleDTO
import vn.vietlife.adminservice.business.auth.entity.Role
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryHasCodeRepository

@Repository
interface RoleRepository : ICategoryHasCodeRepository<Role> {
    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.auth.dto.response.RoleDTO(r, s.name)
        FROM Role r
            LEFT JOIN Site s ON r.siteId = s.id AND s.isActive = true AND s.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL 
                OR CAST(FUNCTION('unaccent', r.name) AS STRING) ILIKE CAST(FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')) AS STRING))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL 
                OR CAST(FUNCTION('unaccent', r.code) AS STRING) ILIKE CAST(FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')) AS STRING))
        AND r.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<RoleDTO>
}
