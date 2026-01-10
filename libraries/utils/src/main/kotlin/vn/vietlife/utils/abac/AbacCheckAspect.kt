package vn.vietlife.utils.abac

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean
import org.springframework.stereotype.Component
import vn.vietlife.utils.feign.common.AbacClient

@Aspect
@Component
@ConditionalOnBean(AbacClient::class)
class AbacCheckAspect(
    private val abacGuard: AbacGuard
) {

    @Around("@annotation(abacCheck)")
    fun check(joinPoint: ProceedingJoinPoint, abacCheck: AbacCheck): Any {
        abacGuard.check(abacCheck.resource, abacCheck.action, abacCheck.idPath, joinPoint.args)

        return joinPoint.proceed()
    }
}
