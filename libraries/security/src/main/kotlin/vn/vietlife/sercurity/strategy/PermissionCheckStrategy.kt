package vn.vietlife.sercurity.strategy

import vn.vietlife.sercurity.VerifyActionParam

/**
 * Strategy interface for permission checking
 * 
 * Allows different implementations:
 * - Resource-based (recommended)
 * - MenuId-based (current)
 * - Hybrid (fallback)
 */
interface PermissionCheckStrategy {
    /**
     * Check if user has required permissions
     * 
     * @param param Verification parameters (userId, menuId/resourceId, siteId, actions, strict)
     * @return true if user has required permissions
     */
    fun verify(param: VerifyActionParam): Boolean
    
    /**
     * Check if this strategy supports the given parameters
     * 
     * @param param Verification parameters
     * @return true if strategy can handle the request
     */
    fun supports(param: VerifyActionParam): Boolean
}

