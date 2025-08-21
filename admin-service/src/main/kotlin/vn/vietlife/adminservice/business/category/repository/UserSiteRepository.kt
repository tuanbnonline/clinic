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
        SELECT new vn.vietlife.adminservice.business.category.dto.response.UserSiteDTO(
            us,'',s.name
        )
        FROM UserSite us
            
            LEFT JOIN Site s ON us.siteId = s.id AND s.isActive=true AND s.isDeleted=false
    """
    )
//    LEFT JOIN User u ON us.userId = u.id AND u.isActive=true AND u.isDeleted=false
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<UserSiteDTO>
}