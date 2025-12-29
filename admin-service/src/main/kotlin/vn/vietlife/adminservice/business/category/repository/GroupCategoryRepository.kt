package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.GroupCategoryDTO
import vn.vietlife.adminservice.business.category.entity.GroupCategory

@Repository
interface GroupCategoryRepository : ICategoryHasCodeRepository<GroupCategory> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.GroupCategoryDTO(c,c2.name) 
        from GroupCategory c
            left join GroupCategory c2 on c2.id = c.parentId and c2.isActive = true and c2.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<GroupCategoryDTO>

    fun existsByCode(code: String): Boolean

    fun findByCodeInAndIsDeletedFalseAndIsActiveTrue(codes: List<String>): List<GroupCategory>
}
