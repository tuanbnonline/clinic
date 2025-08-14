package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.UserRoleDTO
import vn.vietlife.adminservice.business.category.entity.UserRole
import java.util.*


@Repository
interface UserRoleRepository : ICategoryRepository<UserRole> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.UserRoleDTO(
            c,'',r.name
        )
        from UserRole c
            left join Role r on c.roleId = r.id and r.isDeleted = false and r.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<UserRoleDTO>

    fun findByUserId(userId: UUID): List<UserRole>

    fun deleteByUserIdAndSiteId(userId: UUID, siteId: UUID)
}