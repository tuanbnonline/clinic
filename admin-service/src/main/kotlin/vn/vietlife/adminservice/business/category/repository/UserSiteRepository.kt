package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.UserSiteDTO
import vn.vietlife.adminservice.business.category.entity.UserSite

@Repository
interface UserSiteRepository : ICategoryRepository<UserSite> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.UserSiteDTO(
            us,u.fullName,s.name
        )
        from UserSite us
            left join User u on us.userId = u.id and u.isActive=true and u.isDeleted=false
            left join Site s on us.siteId = s.id and s.isActive=true and s.isDeleted=false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<UserSiteDTO>
}