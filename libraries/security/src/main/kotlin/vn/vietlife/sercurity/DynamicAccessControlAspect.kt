package vn.vietlife.sercurity

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import vn.vietlife.core.config.DataSource
import vn.vietlife.core.config.Permission
import vn.vietlife.core.constant.user.UserType
import vn.vietlife.sercurity.service.CacheAsidePermissionMenuService
import vn.vietlife.sercurity.service.DatabaseSecurityService
import vn.vietlife.sercurity.strategy.PermissionCheckStrategyFactory
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.ForbiddenException

@Aspect
@Component
class DynamicAccessControlAspect(
    val requestUtils: RequestUtils,
    val cacheAsidePermissionMenuService: CacheAsidePermissionMenuService,
    val databaseSecurityService: DatabaseSecurityService,
    val securityJDBCClient: SecurityJDBCClient,
    val strategyFactory: PermissionCheckStrategyFactory
) {
    private val logger = LoggerFactory.getLogger(this::class.java)
    val forbidden =
        ForbiddenException("error.403", "Truy cập bị từ chối. Bạn không có quyền truy cập tài nguyên này.")

    //Ko track cac Class hoac Method ko co //@Permission tai Controller
    //
    @Around(
        """execution(public * *(..)) 
        && (
                @annotation(vn.vietlife.core.config.Permission) 
                || @within(vn.vietlife.core.config.Permission)
            )
        &&
        (
            @within(org.springframework.web.bind.annotation.RestController)
            || @within(org.springframework.stereotype.Controller)
        )
    """
    )
    fun checkPermission(joinPoint: ProceedingJoinPoint): Any? {
        val userId = requestUtils.getUserId()
        val menuId = requestUtils.getMenuId()
        val siteId = requestUtils.getSiteId()
        val resourceCode = requestUtils.getResourceCode()
        
        if (userId == null || siteId == null)
            throw forbidden
        
        // ✅ Allow if either menuId or resourceCode is present (resource-based check doesn't require menuId)
        if (menuId == null && resourceCode == null)
            throw forbidden

        val userType = securityJDBCClient.findUserType(userId) ?: throw forbidden
        if (userType == UserType.SYSTEM_ADMIN.name) {
            return joinPoint.proceed()
        }

        val method = joinPoint.signature as MethodSignature

        val methodAnnotation = method.method.getAnnotation(Permission::class.java)
        val classAnnotation = joinPoint.target.javaClass.getAnnotation(Permission::class.java)

        val effectiveAnnotation = methodAnnotation ?: classAnnotation

        if (effectiveAnnotation == null)
            throw forbidden

        // ✅ Log resourceCode nếu có (optional, for debugging)
        if (resourceCode != null) {
            logger.debug("Checking permission with resourceCode: $resourceCode, menuId: $menuId, userId: $userId")
        }

        val param = VerifyActionParam(
            userId, menuId!!, siteId,
            effectiveAnnotation.actions.map {
                it.name
            }.toSet(),
            strict = effectiveAnnotation.strict,
        )
        
        // Use strategy-based permission checking (configurable)
        val isPermitted = if (effectiveAnnotation.dataSource == DataSource.DATABASE) {
            // For DATABASE source, use strategy directly
            val strategy = strategyFactory.getStrategy()
            strategy.verify(param)
        } else {
            // For CACHE source, use existing cache service (which internally uses strategy if needed)
            // For now, keep backward compatibility with existing cache service
            if (cacheAsidePermissionMenuService.isCacheL2Alive) {
                cacheAsidePermissionMenuService.verifyByMergeUserMenuAction(param)
            } else {
                // Fallback to strategy when cache is down
                val strategy = strategyFactory.getStrategy()
                strategy.verify(param)
            }
        }
        
        if (!isPermitted)
            throw forbidden
        // gọi method gốc
        val result = joinPoint.proceed()
        // có thể sửa kết quả trả về
        return result
    }
}