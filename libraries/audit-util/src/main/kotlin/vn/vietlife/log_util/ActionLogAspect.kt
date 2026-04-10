package vn.vietlife.log_util

import com.fasterxml.jackson.databind.ObjectMapper
import com.github.benmanes.caffeine.cache.Caffeine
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
import org.springframework.http.HttpStatus
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Component
import org.springframework.util.DigestUtils
import org.springframework.web.bind.annotation.*
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.payload.BaseResponse
import java.lang.reflect.Method
import java.time.Instant
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Aspect
@Component
class ActionLogAspect(
    private val redissonClient: RedissonClient,
    private val requestUtils: RequestUtils,
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    private val jacksonObjectMapper: ObjectMapper,
    @param:Value("\${spring.application.name}") val serviceName: String
) {
    private val logger = LoggerFactory.getLogger(ActionLogAspect::class.java)
    val ACTION_LOG_KAFKA_TOPIC = "action-log"
    private val traceSetCache = Caffeine.newBuilder()
        .expireAfterWrite(10, TimeUnit.SECONDS)
        .maximumSize(16)
        .build<String, Set<String>>()

    // Executor riêng cho logging async để không block luồng chính
    private val logExecutor: ExecutorService = Executors.newFixedThreadPool(5)

    init {
        logger.info("ActionLogAspect initialized for service: $serviceName")
        logger.info("ActionLogAspect pointcut: execution(* *(..)) && (@within(org.springframework.web.bind.annotation.RestController) || @within(org.springframework.stereotype.Controller))")
    }

    /**
     * Log controller actions (POST, GET, PUT, DELETE, PATCH, ...) to action_log.
     * Có check config - chỉ log nếu method/controller có trong traceSet (Redis).
     * Exclude authentication methods (login, logout, refresh token) - những methods này được xử lý bởi AuthLogAspect.
     */
    @Around(
        """execution(* *(..)) 
        && (
            @annotation(org.springframework.web.bind.annotation.GetMapping) ||
            @annotation(org.springframework.web.bind.annotation.PostMapping) ||
            @annotation(org.springframework.web.bind.annotation.PutMapping) ||
            @annotation(org.springframework.web.bind.annotation.DeleteMapping) ||
            @annotation(org.springframework.web.bind.annotation.PatchMapping) ||
            @annotation(org.springframework.web.bind.annotation.RequestMapping) 
        )
    """
    )
    fun actionLog(joinPoint: ProceedingJoinPoint): Any? {
        // Log ngay đầu để đảm bảo aspect được gọi
        val methodSignature = joinPoint.signature as MethodSignature
//        val targetClass = joinPoint.target::class.java.name
//        logger.info("ActionLogAspect: Intercepted method - $methodSignature, Target: $targetClass")

        val traceId = requestUtils.getTraceId() ?: java.util.UUID.randomUUID()
        val userId = requestUtils.getUserId()
        val siteId = requestUtils.getSiteId()
        val metadata = requestUtils.getMetadata()?.let { jacksonObjectMapper.writeValueAsString(it) }
        val resource = requestUtils.getRequestURI()
        val ipAddress = requestUtils.ipAddress

        // Set traceId to MDC and RequestContextHolder
        MDC.put("trace_id", traceId.toString())
        MDC.put("service_name", serviceName)
        MDC.put("user_id", userId?.toString())
        MDC.put("site_id", siteId?.toString())
        MDC.put("metadata", metadata)

        val className = AopUtils.getTargetClass(joinPoint.target)

        val method = methodSignature.method
//        val methodName = method.name
        val methodGenericString = method.toGenericString()

        // Extract action from HTTP method annotation
        val action = extractAction(method)

        // Check config: mặc định log tất cả nếu traceSet rỗng (chưa có config)
        // Chỉ skip nếu có config (traceSet không rỗng) và method/controller không có trong traceSet
        val mvcTierMd5Hash: String = DigestUtils.md5DigestAsHex(className.name.toByteArray())
        val methodMd5Hash: String = DigestUtils.md5DigestAsHex(methodGenericString.toByteArray())

        val traceSet = getTraceSet(serviceName)
        val containsTier = traceSet.contains(mvcTierMd5Hash)
        val containsMethod = traceSet.contains(methodMd5Hash)

//        logger.info("ActionLog check - Service: $serviceName, Resource: $resource, Class: ${className.name}, Method: $methodName, TierHash: $mvcTierMd5Hash, MethodHash: $methodMd5Hash, ContainsTier: $containsTier, ContainsMethod: $containsMethod, TraceSetSize: $traceSetSize")

        // Mặc định log tất cả nếu traceSet rỗng (chưa có config = mặc định bật)
        // Chỉ skip nếu có config (traceSet không rỗng) và method/controller không có trong traceSet
        if (traceSet.isNotEmpty() && !containsTier && !containsMethod) {
//            logger.info("Skipping action log - method/controller not in trace set (config exists and method disabled). Class: ${className.name}, Method: $methodName, TierHash: $mvcTierMd5Hash, MethodHash: $methodMd5Hash")
            return joinPoint.proceed()
        }

//        logger.info("ActionLogAspect: Logging action - Method: $methodGenericString, Resource: $resource, Action: $action")
        val startTime = System.currentTimeMillis()
        var response: Any? = null
        var errorMessage: String? = null
        var status: Int = HttpStatus.OK.value()
        try {
            response = joinPoint.proceed()
            // Extract status from BaseResponse if available
            status = when (response) {
                is BaseResponse<*> -> response.status
                else -> HttpStatus.OK.value()
            }
            return response
        } catch (ex: Exception) {
            errorMessage = ex.message
            status = HttpStatus.INTERNAL_SERVER_ERROR.value()
            throw ex
        } finally {
            val endTime = System.currentTimeMillis()
            val actionLog = ActionLogDTO().apply {
                timestamp = Instant.now()
                this@apply.serviceName = this@ActionLogAspect.serviceName
                this.userId = userId
                this.traceId = traceId
                this.siteId = siteId
                this.metadata = metadata
                this.source = methodGenericString
                this.resource = resource
                this.action = action
                this.ipAddress = ipAddress
                this.status = status
                request = requestUtils.toJson()
                this.response = jacksonObjectMapper.writeValueAsString(response)
                this.errorMessage = errorMessage
                this.startTime = startTime
                this.endTime = endTime
            }

            // Gửi log bất đồng bộ trong executor riêng để không block luồng chính
            logExecutor.execute {
                try {
                    val actionLogJson = jacksonObjectMapper.writeValueAsString(actionLog)
//                    logger.debug("ActionLogAspect: Sending action log to Kafka - Topic: $ACTION_LOG_KAFKA_TOPIC, Method: $methodGenericString, Action: $action, Resource: $resource")

                    // Gửi message với timeout ngắn để không block
                    val future: CompletableFuture<org.springframework.kafka.support.SendResult<String, Any>> =
                        kafkaTemplate.send(ACTION_LOG_KAFKA_TOPIC, actionLogJson)

                    future.whenComplete { result, ex ->
                        if (ex != null) {
                            logger.error(
                                "ActionLogAspect: Failed to send action log to Kafka - Method: $methodGenericString, Resource: $resource",
                                ex
                            )
                        } else {
//                            logger.debug("ActionLogAspect: Action log sent successfully - Topic: ${result?.recordMetadata?.topic()}, Partition: ${result?.recordMetadata?.partition()}, Offset: ${result?.recordMetadata?.offset()}")
                        }
                    }
                } catch (ex: Exception) {
                    // Catch tất cả exception để không ảnh hưởng đến luồng chính
                    logger.error(
                        "ActionLogAspect: Exception while sending action log to Kafka - Method: $methodGenericString, Resource: $resource",
                        ex
                    )
                }
            }
        }

    }

    private fun getTraceSet(serviceName: String): Set<String> {
        traceSetCache.getIfPresent(serviceName)?.let { return it }

        return try {
            val traceSet: RSet<String> =
                redissonClient.getSet(LOG_ACTION_CONFIG_SERVICE_NAME_KEY_FORMAT.format(serviceName))
            traceSet.readAll().also { traceSetCache.put(serviceName, it) }
        } catch (ex: Exception) {
            // Redis unavailable should not break business flow; fallback to default logging behavior.
            logger.warn("ActionLogAspect: Failed to read traceSet from Redis for service=$serviceName", ex)
            emptySet()
        }
    }

    private fun extractAction(method: Method): String {
        return when {
            method.isAnnotationPresent(PostMapping::class.java) -> "CREATE"
            method.isAnnotationPresent(PutMapping::class.java) -> "UPDATE"
            method.isAnnotationPresent(PatchMapping::class.java) -> "UPDATE"
            method.isAnnotationPresent(DeleteMapping::class.java) -> "DELETE"
            method.isAnnotationPresent(GetMapping::class.java) -> "READ"
            else -> {
                // Try to infer from method name
                val methodName = method.name.lowercase()
                when {
                    methodName.contains("create") || methodName.contains("add") || methodName.contains("insert") -> "CREATE"
                    methodName.contains("update") || methodName.contains("edit") || methodName.contains("modify") -> "UPDATE"
                    methodName.contains("delete") || methodName.contains("remove") -> "DELETE"
                    methodName.contains("config") || methodName.contains("setting") -> "CONFIG"
                    else -> "READ"
                }
            }
        }
    }
}
