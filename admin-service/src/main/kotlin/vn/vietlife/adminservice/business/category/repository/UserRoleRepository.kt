package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.UserRoleDTO
import vn.vietlife.adminservice.business.category.entity.UserRole


@Repository
interface UserRoleRepository : ICategoryRepository<UserRole> {

    @Query(
        """
        select c from UserRole c
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<UserRoleDTO>
}