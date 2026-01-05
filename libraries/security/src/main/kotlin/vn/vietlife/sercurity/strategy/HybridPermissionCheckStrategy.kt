package vn.vietlife.sercurity.strategy

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import vn.vietlife.sercurity.VerifyActionParam

/**
 * Hybrid permission check strategy
 * 
 * Tries Resource-based check first, falls back to MenuId-based if:
 * - menu.resourceId is null
 * - Resource-based check fails
 * 
 * Best of both worlds: optimal when possible, backward compatible always
 */
@Component
class HybridPermissionCheckStrategy(
    private val resourceBasedStrategy: ResourceBasedPermissionCheckStrategy,
    private val menuIdBasedStrategy: MenuIdBasedPermissionCheckStrategy
) : PermissionCheckStrategy {
    
    private val logger = LoggerFactory.getLogger(this::class.java)
    
    override fun supports(param: VerifyActionParam): Boolean {
        // Always support hybrid approach
        return true
    }
    
    override fun verify(param: VerifyActionParam): Boolean {
        // 1. Try Resource-based first (preferred)
        if (resourceBasedStrategy.supports(param)) {
            try {
                val result = resourceBasedStrategy.verify(param)
                if (result) {
                    logger.debug("Permission check passed via Resource-based strategy for menuId: ${param.menuId}")
                    return true
                }
                // If Resource-based returns false, it might be because:
                // - menu has no resourceId
                // - user doesn't have permission
                // Fall through to MenuId-based check
            } catch (e: Exception) {
                logger.debug("Resource-based check failed for menuId: ${param.menuId}, falling back to MenuId-based", e)
                // Fall through to MenuId-based check
            }
        }
        
        // 2. Fallback to MenuId-based (backward compatible)
        logger.debug("Falling back to MenuId-based permission check for menuId: ${param.menuId}")
        return menuIdBasedStrategy.verify(param)
    }
}

