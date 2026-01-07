package vn.vietlife.sercurity.strategy

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Component
import vn.vietlife.sercurity.SecurityJDBCClient
import vn.vietlife.sercurity.UserMenuActionProjection
import vn.vietlife.sercurity.VerifyActionParam
import vn.vietlife.utils.RequestUtils
import java.util.*

/**
 * Permission check strategy based on Resource
 * 
 * Aligns with Permission structure: Permission = Action + Resource
 * More stable and business-aligned than MenuId-based approach
 */
@Component
class ResourceBasedPermissionCheckStrategy(
    private val jdbcClient: JdbcClient,
    private val securityJDBCClient: SecurityJDBCClient,
    private val requestUtils: RequestUtils
) : PermissionCheckStrategy {
    
    override fun supports(param: VerifyActionParam): Boolean {
        // This strategy requires resourceId
        // We'll get it from menuId in the verify method
        return true // Always support, will check resourceId availability in verify
    }
    
    override fun verify(param: VerifyActionParam): Boolean {
        // ✅ Ưu tiên: Lấy resourceCode trực tiếp từ request
        val resourceCode = requestUtils.getResourceCode()
        
        // 1. Get resourceId: ưu tiên từ resourceCode, fallback từ menuId
        val resourceId = if (resourceCode != null) {
            // ✅ Nếu có resourceCode, query resourceId từ code (1 query)
            getResourceIdFromCode(resourceCode)
        } else {
            // ⚠️ Fallback: Lấy từ menuId (2 queries: menu -> resource)
            getResourceIdFromMenuId(param.menuId)
        } ?: return false
        
        // 2. Get user actions for this resource
        val userResourceActions = mergeAllActionByResourceIdAndUserId(
            resourceId = resourceId,
            userId = param.userId,
            siteId = param.siteId
        )
        
        if (userResourceActions.isEmpty()) {
            return false
        }
        
        // 3. Check if user has required actions
        val userActionIds = userResourceActions.mapNotNull { it.actionId }.toSet()
        val allActionsByCode = securityJDBCClient.findAllActions()
            .filter { it.code != null && it.id != null }
            .associateBy { it.code!! }
        
        val requiredActionIds = param.staticActions.mapNotNull { allActionsByCode[it]?.id }.toSet()
        
        if (requiredActionIds.size != param.staticActions.size) {
            return false // Some action codes are unknown
        }
        
        return if (param.strict) {
            // strict: must match exactly
            userActionIds == requiredActionIds
        } else {
            // non-strict: must contain all required
            userActionIds.containsAll(requiredActionIds)
        }
    }
    
    /**
     * Get resourceId from resourceCode (direct lookup)
     */
    private fun getResourceIdFromCode(resourceCode: String): UUID? {
        return jdbcClient.sql("""
            SELECT id 
            FROM system.sys_resource 
            WHERE code = :resourceCode 
              AND is_deleted = FALSE 
              AND is_active = TRUE
        """.trimIndent())
            .param("resourceCode", resourceCode)
            .query(UUID::class.java)
            .optional()
            .orElse(null)
    }
    
    /**
     * Get resourceId from menuId (fallback method)
     */
    private fun getResourceIdFromMenuId(menuId: UUID?): UUID? {
        if (menuId == null) return null
        return jdbcClient.sql("""
            SELECT resource_id 
            FROM system.sys_menu 
            WHERE id = :menuId 
              AND is_deleted = FALSE 
              AND is_active = TRUE
        """.trimIndent())
            .param("menuId", menuId)
            .query(UUID::class.java)
            .optional()
            .orElse(null)
    }
    
    /**
     * Get user actions by resourceId (instead of menuId)
     * 
     * This query joins with sys_menu to filter by resourceId,
     * ensuring we get all permissions for the resource across all menus
     */
    private fun mergeAllActionByResourceIdAndUserId(
        resourceId: UUID,
        userId: UUID,
        siteId: UUID
    ): List<UserMenuActionProjection> {
        return jdbcClient.sql("""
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
            INNER JOIN system.sys_menu m
                ON m.id = surma.menu_id
            WHERE m.resource_id = :resourceId
              AND surma.user_id = :userId
              AND surma.is_active = TRUE
              AND m.is_deleted = FALSE
              AND m.is_active = TRUE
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
        """.trimIndent())
            .param("resourceId", resourceId)
            .param("userId", userId)
            .param("siteId", siteId)
            .query(UserMenuActionProjection::class.java)
            .list()
    }
}

