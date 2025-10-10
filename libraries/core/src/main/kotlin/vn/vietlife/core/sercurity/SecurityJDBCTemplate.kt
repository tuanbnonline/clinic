//package vn.vietlife.core.sercurity
//
//import org.springframework.jdbc.core.BeanPropertyRowMapper
//import org.springframework.jdbc.core.namedparam.MapSqlParameterSource
//import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
//import vn.vietlife.core.sercurity.dto.RoleMenuActionProjection
//
//
//class SecurityJDBCTemplate(val namedParameterJdbcTemplate: NamedParameterJdbcTemplate) {
//    val SQLfindRoleMenuActionByRoleIds = """
//           SELECT rma.id,
//                  rma.role_id,
//                  rma.menu_action_id,
//                  rma.is_active,
//                  rma.is_deleted,
//                  rma.created_at,
//                  rma.created_by,
//                  rma.updated_at,
//                  rma.updated_by
//           FROM system.role_menu_action rma
//           WHERE rma.role_id IN (:roleIds) AND rma.is_active = TRUE AND rma.is_deleted = FALSE
//       """.trimIndent()
//
//    fun findRoleMenuActionByRoleIds(roleIds: List<Long>): List<RoleMenuActionProjection> {
//        val params = MapSqlParameterSource()
//        params.addValue("roleIds", roleIds)
//        return namedParameterJdbcTemplate.query(
//            SQLfindRoleMenuActionByRoleIds,
//            params,
//            BeanPropertyRowMapper(RoleMenuActionProjection::class.java)
//        )
//    }
//}