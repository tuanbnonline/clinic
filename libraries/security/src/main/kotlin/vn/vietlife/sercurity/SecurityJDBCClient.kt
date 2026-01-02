package vn.vietlife.sercurity

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import java.util.*

@Component
class SecurityJDBCClient(val jdbcClient: JdbcClient) {
    fun mergeAllActionByMenuIdAndUserId(menuId: UUID, userId: UUID, siteId: UUID): List<UserMenuActionProjection> {
        // ✅ Ưu tiên custom permissions (isCustom=true) trước default (isCustom=false)
        // Logic: Với mỗi action_id, nếu có custom permission thì chỉ lấy custom, nếu không thì lấy default
        return jdbcClient.sql(
            """    
                SELECT DISTINCT
                   surma.id,
                   surma.role_id,
                   surma.user_id,
                   surma.menu_id,
                   surma.action_id
               FROM system.sys_user_role_menu_action surma
               INNER JOIN system.sys_user_role ur
                   ON ur.user_id = surma.user_id
                  AND ur.role_id = surma.role_id
                  AND ur.site_id = :siteId
               WHERE surma.menu_id = :menuId
                 AND surma.user_id = :userId
                 AND surma.is_active = TRUE
                 AND (
                     -- ✅ Ưu tiên custom: Nếu có custom permission cho action này, chỉ lấy custom
                     surma.is_custom = TRUE
                     OR NOT EXISTS (
                         SELECT 1 
                         FROM system.sys_user_role_menu_action surma_custom
                         INNER JOIN system.sys_user_role ur_custom
                             ON ur_custom.user_id = surma_custom.user_id
                            AND ur_custom.role_id = surma_custom.role_id
                            AND ur_custom.site_id = :siteId
                         WHERE surma_custom.user_id = surma.user_id
                           AND surma_custom.menu_id = surma.menu_id
                           AND surma_custom.action_id = surma.action_id
                           AND surma_custom.is_custom = TRUE
                           AND surma_custom.is_active = TRUE
                     )
                 )
           """.trimIndent()
        ).param("menuId", menuId)
            .param("userId", userId)
            .param("siteId", siteId)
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