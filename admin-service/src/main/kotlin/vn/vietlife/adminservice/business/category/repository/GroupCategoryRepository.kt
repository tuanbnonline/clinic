package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.GroupCategoryDTO
import vn.vietlife.adminservice.business.category.entity.GroupCategory

@Repository
interface GroupCategoryRepository : ICategoryRepository<GroupCategory> {

    @Query(
        """
        select c from GroupCategory c
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun search(searchModel: SearchModel, pageable: Pageable): Page<GroupCategoryDTO>

    fun existsByCode(code: String): Boolean

}
