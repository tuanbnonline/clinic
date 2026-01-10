package vn.vietlife.log_util

// Disabled: replaced by ActionLogAspect and AuthLogAspect
// This class is kept for reference but is no longer active

/*
import com.fasterxml.jackson.databind.ObjectMapper
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.redisson.api.RSet
import org.redisson.api.RedissonClient
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.aop.support.AopUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import org.springframework.util.DigestUtils
import vn.vietlife.utils.RequestUtils
import java.time.Instant

@Aspect
@Component
class AuditLogAspect(
    private val redissonClient: RedissonClient,
    private val requestUtils: RequestUtils,
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    private val jacksonObjectMapper: ObjectMapper,
    @param:Value("\${spring.application.name}") val serviceName: String
) {
    private val logger = LoggerFactory.getLogger(AuditLogAspect::class.java)
    val AUDIT_LOG_KAFKA_TOPIC = "audit-log"

    @Around(
        """execution(public * *(..)) 
        && (
                @within(org.springframework.web.bind.annotation.RestController)
            || @within(org.springframework.stereotype.Controller)
        )
    """
    )
    fun audit(joinPoint: ProceedingJoinPoint): Any? {
        val traceId = requestUtils.getTraceId()
        val userId = requestUtils.getUserId()
        val siteId = requestUtils.getSiteId()
        val metadata = requestUtils.getMetadata()?.let { jacksonObjectMapper.writeValueAsString(it) }
        val resource = requestUtils.getRequestURI()

        MDC.put("service_name", serviceName)
        MDC.put("trace_id", traceId?.toString())
        MDC.put("user_id", userId?.toString())
        MDC.put("site_id", siteId?.toString())
        MDC.put("metadata", metadata)

        val className = AopUtils.getTargetClass(joinPoint.target)
        val methodGenericString = (joinPoint.signature as MethodSignature).method.toGenericString()

        //là @RestController or @Service If @Around
        val mvcTierMd5Hash: String = DigestUtils.md5DigestAsHex(className.name.toByteArray())
        val methodMd5Hash: String = DigestUtils.md5DigestAsHex(methodGenericString.toByteArray())

        val traceSet: RSet<String> =
            redissonClient.getSet(LOG_ACTION_CONFIG_SERVICE_NAME_KEY_FORMAT.format(serviceName))
        
        val containsTier = traceSet.contains(mvcTierMd5Hash)
        val containsMethod = traceSet.contains(methodMd5Hash)
        
        logger.debug("AuditLog check - Service: $serviceName, Resource: $resource, TierHash: $mvcTierMd5Hash, MethodHash: $methodMd5Hash, ContainsTier: $containsTier, ContainsMethod: $containsMethod")
        
        //Nếu ko là tier và method cần trace thì bỏ qua
        if (!containsTier && !containsMethod) {
            logger.debug("Skipping audit log - method/controller not in trace set")
            return joinPoint.proceed()
        }
        
        logger.debug("Audit logging enabled for method: $methodGenericString")
        val startTime = System.currentTimeMillis()
        var response: Any? = null
        var errorMessage: String? = null
        try {
            response = joinPoint.proceed()
            return response
        } catch (ex: Exception) {
            errorMessage = ex.message
            throw ex
        } finally {
            val endTime = System.currentTimeMillis()
            val auditLog = AuditLogDTO().apply {
                timestamp = Instant.now()
                this@apply.serviceName = this@AuditLogAspect.serviceName
                this.userId = userId
                this.traceId = traceId
                this.siteId = siteId
                this.metadata = metadata
                this.source = methodGenericString
                this.resource = resource
                request = requestUtils.toJson()
                this.response = jacksonObjectMapper.writeValueAsString(response)
                this.errorMessage = errorMessage
                this.startTime = startTime
                this.endTime = endTime
            }

            kafkaTemplate.send(AUDIT_LOG_KAFKA_TOPIC, jacksonObjectMapper.writeValueAsString(auditLog))
        }

    }
}
*/
