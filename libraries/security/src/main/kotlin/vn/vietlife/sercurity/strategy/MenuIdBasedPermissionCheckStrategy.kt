package vn.vietlife.sercurity.strategy

import org.springframework.stereotype.Component
import vn.vietlife.sercurity.SecurityJDBCClient
import vn.vietlife.sercurity.VerifyActionParam

/**
 * Permission check strategy based on MenuId (current implementation)
 * 
 * UI-dependent but simpler, no mapping needed
 */
@Component
class MenuIdBasedPermissionCheckStrategy(
    private val securityJDBCClient: SecurityJDBCClient
) : PermissionCheckStrategy {
    
    override fun supports(param: VerifyActionParam): Boolean {
        // Always support menuId-based check
        return true
    }
    
    override fun verify(param: VerifyActionParam): Boolean {
        // Use existing implementation
        val userRoleMenuActions = securityJDBCClient.mergeAllActionByMenuIdAndUserId(
            param.menuId,
            param.userId,
            param.siteId
        )
        
        if (userRoleMenuActions.isEmpty()) {
            return false
        }
        
        val userActionIds = userRoleMenuActions.mapNotNull { it.actionId }.toSet()
        val allActionsByCode = securityJDBCClient.findAllActions()
            .filter { it.code != null && it.id != null }
            .associateBy { it.code!! }
        
        val requiredActionIds = param.staticActions.mapNotNull { allActionsByCode[it]?.id }.toSet()
        
        if (requiredActionIds.size != param.staticActions.size) {
            return false
        }
        
        return if (param.strict) {
            userActionIds == requiredActionIds
        } else {
            userActionIds.containsAll(requiredActionIds)
        }
    }
}

