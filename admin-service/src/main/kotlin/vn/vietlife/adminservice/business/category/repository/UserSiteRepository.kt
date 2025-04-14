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
        select c from UserSite c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<UserSiteDTO>
}