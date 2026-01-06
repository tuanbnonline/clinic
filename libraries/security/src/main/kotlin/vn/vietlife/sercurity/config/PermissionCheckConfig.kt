package vn.vietlife.sercurity.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

/**
 * Configuration for permission checking strategy
 * 
 * Usage in application.properties:
 * ```
 * security.permission-check.mode=RESOURCE|MENU_ID|HYBRID
 * security.permission-check.fallback-enabled=true
 * security.permission-check.cache-menu-to-resource=true
 * ```
 */
@Configuration
@ConfigurationProperties(prefix = "security.permission-check")
data class PermissionCheckConfig(
    /**
     * Permission check mode:
     * - RESOURCE: Check by resourceId (recommended, aligns with Permission structure)
     * - MENU_ID: Check by menuId (current implementation, UI-dependent)
     * - HYBRID: Try Resource first, fallback to MenuId if resourceId is null
     * 
     * Default: HYBRID (for backward compatibility and flexibility)
     */
    var mode: PermissionCheckMode = PermissionCheckMode.HYBRID,
    
    /**
     * Enable fallback when Resource mode fails (e.g., menu has no resourceId)
     * Only effective when mode = RESOURCE
     * 
     * Default: true
     */
    var fallbackEnabled: Boolean = true,
    
    /**
     * Cache menuId -> resourceId mapping for performance
     * 
     * Default: true
     */
    var cacheMenuToResource: Boolean = true,
    
    /**
     * Cache TTL in seconds for menu-to-resource mapping
     * 
     * Default: 3600 (1 hour)
     */
    var menuResourceCacheTtl: Long = 3600
)

enum class PermissionCheckMode {
    /**
     * Check permission by resourceId
     * - Aligns with Permission structure (Action + Resource)
     * - Consistent with ABAC
     * - More stable (business concept, not UI-dependent)
     * - Requires menu.resourceId to be set
     */
    RESOURCE,
    
    /**
     * Check permission by menuId
     * - Current implementation
     * - UI-dependent (may change with redesign)
     * - Simpler (no mapping needed)
     */
    MENU_ID,
    
    /**
     * Hybrid: Try Resource first, fallback to MenuId
     * - Best of both worlds
     * - Backward compatible
     * - Flexible for gradual migration
     */
    HYBRID
}

