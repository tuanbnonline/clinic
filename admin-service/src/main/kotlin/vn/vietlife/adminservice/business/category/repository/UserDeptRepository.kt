package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.UserDeptDTO
import vn.vietlife.adminservice.business.category.dto.response.UserDeptSearchResponse
import vn.vietlife.adminservice.business.category.dto.response.UserDeptSearchRequest
import vn.vietlife.adminservice.business.category.entity.UserDept
import java.util.*

@Repository
interface UserDeptRepository : ICategoryRepository<UserDept> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.UserDeptDTO(c,'',d.name)
        from UserDept c
            left join Department d on c.deptId = d.id and d.isDeleted = false and d.isActive = true
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<UserDeptDTO>

    fun findByUserId(userId: UUID): List<UserDept>

    fun deleteByUserIdAndSiteId(userId: UUID, siteId: UUID)

    @Query(
        """
          SELECT 
            ud.id AS id,
            ud.deptId as deptId,
            d.name AS deptName,
            ud.siteId AS siteId
          FROM UserDept ud
          LEFT JOIN Department d ON d.id = ud.deptId AND d.isActive = true AND d.isDeleted = false
          WHERE (coalesce(:#{#searchModel.userId}, null) is null OR ud.userId = :#{#searchModel.userId})
          AND (coalesce(:#{#searchModel.siteId}, null) is null OR d.siteId = :#{#searchModel.siteId})
    """
    )
    fun search(searchModel: UserDeptSearchRequest, pageable: Pageable): Page<UserDeptSearchResponse>
}