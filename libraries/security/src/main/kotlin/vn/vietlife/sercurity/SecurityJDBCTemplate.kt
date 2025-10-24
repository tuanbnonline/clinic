package vn.vietlife.sercurity

import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import vn.vietlife.sercurity.dto.ActionProjection
import vn.vietlife.sercurity.dto.RoleMenuActionProjection
import vn.vietlife.sercurity.dto.UserMenuActionProjection
import vn.vietlife.sercurity.dto.UserSiteRoleProjection
import java.util.*

@Component
class SecurityJDBCTemplate(val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) {
    private val SQLfindAllActionByMenuIdAndRoleIdIn = """
           SELECT  srma.id,
                   srma.role_id,
                   srma.menu_id,
                   srma.action
           FROM system.sys_role_menu_action srma
           WHERE srma.role_id IN (:roleIds) AND srma.menu_id = :menuId
       """.trimIndent()

    fun findAllActionByMenuIdAndRoleIdIn(menuId: UUID, roleIds: List<UUID>): List<RoleMenuActionProjection> {
        val params = MapSqlParameterSource()
        params.addValue("menuId", menuId)
        params.addValue("roleIds", roleIds)
        return namedParameterJdbcTemplate.query(
            SQLfindAllActionByMenuIdAndRoleIdIn,
            params,
            BeanPropertyRowMapper(RoleMenuActionProjection::class.java)
        )
    }

    private val SQLmergeAllActionByMenuIdAndUserId = """
           SELECT DISTINCT
                   surma.user_id,
                   surma.menu_id,
                   surma.action_id
           FROM system.sys_user_role_menu_action surma
           WHERE surma.menu_id = :menuId AND surma.user_id = :userId
       """.trimIndent()

    fun mergeAllActionByMenuIdAndUserId(menuId: UUID, userId: UUID): List<UserMenuActionProjection> {
        val params = MapSqlParameterSource()
        params.addValue("menuId", menuId)
        params.addValue("userId", userId)
        return namedParameterJdbcTemplate.query(
            SQLmergeAllActionByMenuIdAndUserId,
            params,
            BeanPropertyRowMapper(UserMenuActionProjection::class.java)
        )
    }

    private val SQLfindAllRoleByUserIdAndSiteId = """
           SELECT  sul.id,
                   sul.role_id,
                   sul.user_id,
                   sul.site_id
           FROM system.sys_user_role sul
           WHERE sul.user_id = :userId AND sul.site_id = :siteId
       """.trimIndent()

    fun findAllRoleIdByUserIdAndSiteId(userId: UUID, siteId: UUID): List<UserSiteRoleProjection> {
        val params = MapSqlParameterSource()
        params.addValue("userId", userId)
        params.addValue("siteId", siteId)
        return namedParameterJdbcTemplate.query(
            SQLfindAllRoleByUserIdAndSiteId,
            params,
            BeanPropertyRowMapper(UserSiteRoleProjection::class.java)
        )
    }

    fun findAllActions(): List<ActionProjection> {
        return namedParameterJdbcTemplate.query(
            """
                SELECT a.id, a.code FROM system.sys_action a WHERE a.is_active = TRUE
            """.trimIndent(),
            MapSqlParameterSource(),
            BeanPropertyRowMapper(ActionProjection::class.java)
        )
    }

    fun findUserType(userId: UUID): String? {
        return namedParameterJdbcTemplate.queryForObject(
            """
                SELECT CAST(u.user_type AS text) FROM system.sys_user u WHERE u.id = :userId
            """.trimIndent(),
            MapSqlParameterSource().addValue("userId", userId),
            String::class.java
        )
    }
}