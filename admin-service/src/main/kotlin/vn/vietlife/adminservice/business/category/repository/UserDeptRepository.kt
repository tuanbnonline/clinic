package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.UserDeptDTO
import vn.vietlife.adminservice.business.category.entity.UserDept
import java.util.*

@Repository
interface UserDeptRepository : ICategoryRepository<UserDept> {

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.UserDeptDTO(c,'',d.name)
        FROM UserDept c
            LEFT JOIN Department d ON c.deptId = d.id AND d.isDeleted = false AND d.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<UserDeptDTO>

    fun findByUserId(userId: UUID): List<UserDept>

    fun deleteByUserIdAndSiteId(userId: UUID, siteId: UUID)
}