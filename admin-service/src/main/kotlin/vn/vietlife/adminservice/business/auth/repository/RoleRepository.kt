package vn.vietlife.adminservice.business.auth.repository

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository
import vn.vietlife.adminservice.business.auth.dto.response.RoleDTO
import vn.vietlife.adminservice.business.auth.dto.response.RoleProjection
import vn.vietlife.adminservice.business.auth.entity.Role
import vn.vietlife.adminservice.business.category.dto.SearchModel
import vn.vietlife.adminservice.business.category.repository.ICategoryHasCodeRepository
import vn.vietlife.core.constant.user.UserStatus
import java.util.UUID

@Repository
interface RoleRepository : ICategoryHasCodeRepository<Role> {

    @Query(
        """
        select new vn.vietlife.adminservice.business.auth.dto.response.RoleDTO(
            r, s.name
        )
        from Role r
            left join Site s on r.siteId = s.id and s.isActive = true and s.isDeleted = false
        where (coalesce(:#{#searchModel.name},null) is null or lower(r.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        and (coalesce(:#{#searchModel.code},null) is null or lower(r.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        and r.isDeleted = false
    """
    )
    override fun searchCommon(searchModel: SearchModel, pageable: Pageable): Page<RoleDTO>

    @Query(
        """
        SELECT
            r.id              AS id,
            r.code            AS code,
            r.name            AS name,
            r.description     AS description,
            r.is_active       AS isActive,
            r.is_deleted      AS isDeleted,
            r.order_num       AS orderNum,
        
            s.id              AS siteId,
            s.name            AS siteName
        
        FROM system.sys_role r
        LEFT JOIN system.sys_site s
            ON r.site_id = s.id
            AND s.is_active = TRUE
            AND s.is_deleted = FALSE
        
        WHERE r.is_deleted = FALSE
        AND (coalesce(:#{#searchModel.name},null) is null or lower(r.name) like concat('%',lower(:#{#searchModel.name}),'%'))
        AND (coalesce(:#{#searchModel.code},null) is null or lower(r.code) like concat('%',lower(:#{#searchModel.code}),'%'))
        AND (coalesce(:#{#searchModel.siteId},null) is null or s.id = :#{#searchModel.siteId})
        AND r.site_id = :siteIdLogin
        
    """,
        countQuery = """
            SELECT
                count(*)
            FROM system.sys_role r
            LEFT JOIN system.sys_site s
                ON r.site_id = s.id
                AND s.is_active = TRUE
                AND s.is_deleted = FALSE
            
            WHERE r.is_deleted = FALSE
            AND (coalesce(:#{#searchModel.name},null) is null or lower(r.name) like concat('%',lower(:#{#searchModel.name}),'%'))
            AND (coalesce(:#{#searchModel.code},null) is null or lower(r.code) like concat('%',lower(:#{#searchModel.code}),'%'))
            AND (coalesce(:#{#searchModel.siteId},null) is null or s.id = :#{#searchModel.siteId})
            AND r.site_id = :siteIdLogin
        """,
        nativeQuery = true
    )
    fun searchCommonCustom(
        siteIdLogin: UUID?,
        searchModel: SearchModel,
        pageable: Pageable,
        userStatus: String = UserStatus.ACTIVE.name,
        isSystemAdmin: Boolean? = false
    ): Page<RoleProjection>

    fun findByIdIn(ids: List<UUID>): List<Role>

    fun findBySiteIdAndIsDeletedFalseAndIsActiveTrue(siteId: UUID): List<Role>

    @Query(
        """
        SELECT
            r.id              AS id,
            r.code            AS code,
            r.name            AS name,
            r.description     AS description,
            r.is_active       AS isActive,
            r.is_deleted      AS isDeleted,
            r.order_num       AS orderNum,
            s.id              AS siteId,
            s.name            AS siteName
        
        FROM system.sys_role r
        LEFT JOIN system.sys_site s
            ON r.site_id = s.id
            AND s.is_active = TRUE
            AND s.is_deleted = FALSE
        
        WHERE r.is_deleted = FALSE AND r.is_active = TRUE
        
    """,
    nativeQuery = true
    )
    fun getListRole(): List<RoleProjection>
}
