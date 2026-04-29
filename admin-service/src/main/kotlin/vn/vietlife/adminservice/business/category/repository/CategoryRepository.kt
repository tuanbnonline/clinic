package vn.vietlife.adminservice.business.category.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.category.dto.BaseCategory
import vn.vietlife.adminservice.business.category.dto.CategorySearchModel
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.dto.response.CategoryDTO
import vn.vietlife.adminservice.business.category.dto.response.CategoryProjection
import vn.vietlife.adminservice.business.category.entity.Category
import vn.vietlife.adminservice.business.category.entity.ServicePrice
import java.util.*

@Repository
interface CategoryRepository : ICategoryHasCodeRepository<Category>, CategoryRepositoryCustom {


    @Query(
        """
        select new vn.vietlife.adminservice.business.category.dto.response.CategoryDTO(c,gc.name,pc.name)
        from Category c
            left join GroupCategory gc on c.groupId = gc.id and gc.isDeleted = false and gc.isActive = true
            left join Category pc on c.parentId = pc.id and gc.isDeleted = false and gc.isActive = true
        where (coalesce(:#{#searchModel.name},null) is null or lower(c.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(c.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and (coalesce(:#{#searchModel.groupId},null) is null or c.groupId = :#{#searchModel.groupId})
        and c.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<CategoryDTO>


    @Query(
        """
        select c from Category c 
            join GroupCategory gc on c.groupId = gc.id
        where (coalesce(:#{#searchModel.ids},null) is null or c.id in :#{#searchModel.ids}  )
        and (coalesce(:#{#searchModel.groupCode},null) is null or :#{#searchModel.groupCode} = gc.code )
        and (coalesce(:#{#searchModel.code},null) is null or :#{#searchModel.code} = c.code )
        and c.isDeleted = false
        and c.isActive = true
        and gc.isDeleted = false
        and gc.isActive = true
    """
    )
    fun searchDetail(searchModel: CategorySearchModel, pageable: Pageable): Page<Category>


    @Query(
        """
        select max(c.id)
        from Category c
            join GroupCategory gc on c.groupId = gc.id and gc.code = :groupCode and gc.isDeleted = false and gc.isActive = true
        where c.code = :approveCode and c.isDeleted = false and c.isActive = true
        
    """
    )
    fun findApproveId(approveCode: String = ServicePrice.State.APPROVED.name, groupCode: String?): UUID?

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.BaseCategory(c) FROM Category c
            LEFT JOIN GroupCategory gc on c.groupId = gc.id and gc.isDeleted = false and c.isActive = true
        WHERE c.isDeleted = false AND c.isActive = true AND gc.code = :groupCode
        ORDER BY c.orderNum ASC
    """
    )
    fun findAllActiveByGroupCode(groupCode: String): List<BaseCategory>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.BaseCategory(c) FROM Category c
            LEFT JOIN GroupCategory gc on c.groupId = gc.id and gc.isDeleted = false and c.isActive = true
        WHERE c.isDeleted = false AND c.isActive = true AND gc.id = :groupId
        ORDER BY c.orderNum ASC
    """
    )
    fun findAllActiveByGroupId(groupId: UUID): List<BaseCategory>

    @Query(
        """
        select c
        from Category c
        where c.groupId = :groupId and c.code = :code and c.isDeleted = :isDeleted
    """
    )
    fun findAllByGroupIdAndCodeAndIsDeleted(
        groupId: UUID,
        code: String,
        isDeleted: Boolean = false
    ): List<Category>

    fun findByCodeAndIsDeletedFalseAndIsActiveTrue(code: String): Category?
    fun findByCodeInAndIsDeletedFalseAndIsActiveTrue(codes: List<String>): List<Category>

    @Query(
        """
            SELECT c.name
            FROM system.sys_category c
            WHERE (:names IS NULL OR c.name IN (:names))
              AND c.is_deleted = false
              AND c.is_active = true
        """,
        nativeQuery = true
    )
    fun findByNameIn(
        @Param("names") names: List<String>?
    ): List<String>

    @Query(
        """
        SELECT new vn.vietlife.adminservice.business.category.dto.BaseCategory(c) FROM Category c
            LEFT JOIN GroupCategory gc on c.groupId = gc.id and gc.isDeleted = false and c.isActive = true
        WHERE c.isDeleted = false AND c.isActive = true AND gc.code = :groupCode
        AND c.parentId = :parentId
        ORDER BY c.orderNum ASC
    """
    )
    fun findByNameAndParentId(groupCode: String, parentId: UUID): List<BaseCategory>

    //fun findByGroupCodeAndIsDeletedFalseAndIsActiveTrue(groupCode: String): List<Category>

    @Query(
        """
            SELECT 
                c.id as id,
                c.code as code,
                c.name as name,
                c.description as description,
                c.is_active as isActive,
                c.order_num as orderNum,
                c.group_id as groupId,
                c.group_code as groupCode,
                sgc.name as groupName,
                c.is_default as isDefault,
                c.parent_id as parentId,
                p.name as parentName
            FROM system.sys_category c
            LEFT JOIN system.sys_group_category sgc 
                ON sgc.id = c.group_id
            LEFT JOIN system.sys_category p 
                ON p.id = c.parent_id
            WHERE (:code IS NULL OR sgc.code = :code)
              AND c.is_deleted = false
              AND c.is_active = true
        """,
        nativeQuery = true
    )
    fun findByGroupCode(
        @Param("code") code: String?
    ): List<CategoryProjection>

}