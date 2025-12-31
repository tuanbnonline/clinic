package vn.vietlife.utils.abac

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.springframework.stereotype.Component

@Aspect
@Component
class AbacCheckAspect(
    private val abacGuard: AbacGuard
) {

    @Around("@annotation(abacCheck)")
    fun check(joinPoint: ProceedingJoinPoint, abacCheck: AbacCheck): Any {
        abacGuard.check(abacCheck.resource, abacCheck.action, abacCheck.idPath, joinPoint.args)

        return joinPoint.proceed()
    }
}
