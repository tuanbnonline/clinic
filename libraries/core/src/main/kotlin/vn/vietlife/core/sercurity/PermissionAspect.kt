package vn.vietlife.core.sercurity

import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory
import org.springframework.data.redis.core.RedisTemplate
import org.springframework.stereotype.Component

@Aspect
@Component
class PermissionAspect(val redisTemplate: RedisTemplate<String?, Any?>) {
    private val logger = LoggerFactory.getLogger(this::class.java)

    @Around("@within(vn.vietlife.core.sercurity.Permission)")
    fun checkPermission(joinPoint: ProceedingJoinPoint): Any? {
        println("[AOP] Before proceed()")
        val targetClass = joinPoint.target.javaClass.getAnnotation(Permission::class.java)

        val source = targetClass?.source

        // gọi method gốc
        val result = joinPoint.proceed()

        println("[AOP] After proceed() — result = $result")

        // có thể sửa kết quả trả về
        return result
    }
}