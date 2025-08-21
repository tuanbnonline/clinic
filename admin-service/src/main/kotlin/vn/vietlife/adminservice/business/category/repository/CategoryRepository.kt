package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.dto.CategorySearchModel
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.CategoryDTO
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import java.util.*

@Repository
interface CategoryRepository : ICategoryHasCodeRepository<Category> {


    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.response.CategoryDTO(c,gc.name,pc.name)
        FROM Category c
            LEFT JOIN GroupCategory gc ON c.groupId = gc.id AND gc.isDeleted = false AND gc.isActive = true
            LEFT JOIN Category pc ON c.parentId = pc.id AND gc.isDeleted = false AND gc.isActive = true
        WHERE (COALESCE(:#{#searchModel.name}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.name) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.name}, '%')))
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR CAST(FUNCTION('unaccent', c.code) AS STRING) ILIKE FUNCTION('unaccent', CONCAT('%', :#{#searchModel.code}, '%')))
        AND (COALESCE(:#{#searchModel.groupId}, NULL) IS NULL OR c.groupId = :#{#searchModel.groupId})
        AND c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<CategoryDTO>


    @Query(
        """
        SELECT c FROM Category c 
            JOIN GroupCategory gc ON c.groupId = gc.id
        WHERE (COALESCE(:#{#searchModel.ids}, NULL) IS NULL OR c.id IN :#{#searchModel.ids}  )
        AND (COALESCE(:#{#searchModel.groupCode}, NULL) IS NULL OR :#{#searchModel.groupCode} = gc.code )
        AND (COALESCE(:#{#searchModel.code}, NULL) IS NULL OR :#{#searchModel.code} = c.code )
        AND c.isDeleted = false
        AND c.isActive = true
        AND gc.isDeleted = false
        AND gc.isActive = true
    """
    )
    fun searchDetail(searchModel: CategorySearchModel, pageable: Pageable): Page<Category>


    @Query(
        """
        SELECT max(c.id)
        FROM Category c
            JOIN GroupCategory gc ON c.groupId = gc.id AND gc.code = :groupCode AND gc.isDeleted = false AND gc.isActive = true
        WHERE c.code = :approveCode AND c.isDeleted = false AND c.isActive = true
        
    """
    )
    fun findApproveId(approveCode: String = ServicePrice.State.APPROVED.name, groupCode: String?): UUID?

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.BaseCategory(c) FROM Category c
            LEFT JOIN GroupCategory gc ON c.groupId = gc.id AND gc.isDeleted = false AND c.isActive = true
        WHERE c.isDeleted = false AND c.isActive = true AND gc.code = :groupCode
        ORDER BY c.orderNum ASC
    """
    )
    fun findAllActiveByGroupCode(groupCode: String): List<BaseCategory>

    @Query(
        """
        SELECT c
        FROM Category c
        WHERE c.groupId = :groupId AND c.code = :code AND c.isDeleted = :isDeleted
    """
    )
    fun findAllByGroupIdAndCodeAndIsDeleted(
        groupId: UUID,
        code: String,
        isDeleted: Boolean = false
    ): List<Category>

    fun findByCodeAndIsDeletedFalseAndIsActiveTrue(code: String): Category?
}