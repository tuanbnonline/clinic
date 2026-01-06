package vn.vietlife.sercurity.strategy

import org.springframework.stereotype.Component
import vn.vietlife.sercurity.config.PermissionCheckConfig
import vn.vietlife.sercurity.config.PermissionCheckMode

/**
 * Factory for creating permission check strategies based on configuration
 * 
 * Supports runtime strategy selection via configuration
 */
@Component
class PermissionCheckStrategyFactory(
    private val config: PermissionCheckConfig,
    private val resourceBasedStrategy: ResourceBasedPermissionCheckStrategy,
    private val menuIdBasedStrategy: MenuIdBasedPermissionCheckStrategy,
    private val hybridStrategy: HybridPermissionCheckStrategy
) {
    
    /**
     * Get the appropriate strategy based on configuration
     */
    fun getStrategy(): PermissionCheckStrategy {
        return when (config.mode) {
            PermissionCheckMode.RESOURCE -> {
                if (config.fallbackEnabled) {
                    // Use hybrid but prefer resource
                    hybridStrategy
                } else {
                    resourceBasedStrategy
                }
            }
            PermissionCheckMode.MENU_ID -> menuIdBasedStrategy
            PermissionCheckMode.HYBRID -> hybridStrategy
        }
    }
    
    /**
     * Get strategy for a specific mode (for testing or dynamic switching)
     */
    fun getStrategy(mode: PermissionCheckMode): PermissionCheckStrategy {
        return when (mode) {
            PermissionCheckMode.RESOURCE -> resourceBasedStrategy
            PermissionCheckMode.MENU_ID -> menuIdBasedStrategy
            PermissionCheckMode.HYBRID -> hybridStrategy
        }
    }
}

