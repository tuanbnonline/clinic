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
        SELECT new vn.vietlife.adminservice.business.category.dto.response.GroupCategoryDTO(c,c2.name) 
        FROM GroupCategory c
            LEFT JOIN GroupCategory c2 ON c2.id = c.parentId AND c2.isActive = true AND c2.isDeleted = false
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<GroupCategoryDTO>

    fun existsByCode(code: String): Boolean

}
