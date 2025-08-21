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
        select new vn.vietlife.adminservice.business.auth.dto.response.RoleDTO(
            r, s.name
        )
        from Role r
            left join Site s on r.siteId = s.id and s.isActive = true and s.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(function('unaccent', r.name)) like concat('%',lower(function('unaccent', :#{#searchModel.name})),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(function('unaccent', r.code)) like concat('%',lower(function('unaccent', :#{#searchModel.code})),'%'))
        and r.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<RoleDTO>
}
