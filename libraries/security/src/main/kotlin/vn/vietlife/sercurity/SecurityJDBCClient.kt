package vn.vietlife.sercurity

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.util.*

@Component
class SecurityJDBCClient(val jdbcClient: JdbcClient) {
    fun mergeAllActionByMenuIdAndUserId(menuId: UUID, userId: UUID): List<UserMenuActionProjection> {
        return jdbcClient.sql(
            """    
                SELECT DISTINCT
                   surma.user_id,
                   surma.menu_id,
                   surma.action_id
               FROM system.sys_user_role_menu_action surma
               WHERE surma.menu_id = :menuId AND surma.user_id = :userId
           """.trimIndent()
        ).param("menuId", menuId)
            .param("userId", userId)
            .query(UserMenuActionProjection::class.java)
            .list()
    }


    fun findAllActions(): List<ActionProjection> {
        return jdbcClient.sql(
            """
                SELECT a.id, a.code FROM system.sys_action a WHERE a.is_active = TRUE
            """.trimIndent()
        ).query(ActionProjection::class.java).list()
    }

    fun findUserType(userId: UUID): String? {
        return jdbcClient.sql(
            """
                SELECT CAST(u.user_type AS text) FROM system.sys_user u WHERE u.id = :userId
            """.trimIndent()
        ).param("userId", userId)
            .query(String::class.java)
            .single()
    }
}