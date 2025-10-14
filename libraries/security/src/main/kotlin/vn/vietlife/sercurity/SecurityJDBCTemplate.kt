package vn.vietlife.sercurity

import org.springframework.jdbc.core.BeanPropertyRowMapper
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Component
import vn.vietlife.sercurity.dto.RoleMenuActionProjection
import vn.vietlife.sercurity.dto.UserSiteRoleProjection
import java.util.UUID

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

}