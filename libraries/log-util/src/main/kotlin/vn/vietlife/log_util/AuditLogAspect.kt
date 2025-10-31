package vn.vietlife.log_util

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.redisson.api.RSet
import org.redisson.api.RedissonClient
import org.springframework.aop.support.AopUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.util.DigestUtils

@Aspect
@Component
class AuditLogAspect(
    private val redissonClient: RedissonClient,
    @param:Value("\${spring.application.name}") val serviceName: String
) {

    @Around(
        """execution(public * *(..)) 
        && (
                @within(org.springframework.web.bind.annotation.RestController)
            || @within(org.springframework.stereotype.Controller)
        )
    """
    )
    fun log(joinPoint: ProceedingJoinPoint): Any? {
        val className = AopUtils.getTargetClass(joinPoint.target)
        val md5Hash: String = DigestUtils.md5DigestAsHex(className.name.toByteArray())
        val traceSet: RSet<String> =
            redissonClient.getSet(LOG_ACTION_CONFIG_SERVICE_NAME_KEY_FORMAT.format(serviceName))
        if(traceSet.contains(md5Hash))

    }
}