package vn.vietlife.log_util

import com.fasterxml.jackson.databind.ObjectMapper
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.aspectj.lang.reflect.MethodSignature
import org.slf4j.LoggerFactory
import org.slf4j.MDC
import org.springframework.aop.support.AopUtils
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.SendResult
import org.springframework.stereotype.Component
import org.springframework.web.context.request.RequestContextHolder
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.payload.BaseResponse
import java.time.Instant
import java.util.*
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Aspect
@Component
class AuthLogAspect(
    private val requestUtils: RequestUtils,
    private val kafkaTemplate: KafkaTemplate<String, Any>,
    private val jacksonObjectMapper: ObjectMapper,
    @param:Value("\${spring.application.name}") val serviceName: String
) {
    private val logger = LoggerFactory.getLogger(AuthLogAspect::class.java)
    val AUDIT_LOG_KAFKA_TOPIC = "audit-log"
    
    // Executor riêng cho logging async để không block luồng chính
    private val logExecutor: ExecutorService = Executors.newFixedThreadPool(5)
    
    init {
        logger.info("AuthLogAspect initialized for service: $serviceName")
    }

    /**
     * Log authentication events (login, logout, refresh token) to audit_log.
     * Không check config - luôn log tất cả authentication events.
     */
    @Around(
        """execution(* vn.vietlife.authservice.controller.AuthController.login(..))
        || execution(* vn.vietlife.authservice.controller.AuthController.internalLogin(..))
        || execution(* vn.vietlife.authservice.controller.AuthController.logout(..))
        || execution(* vn.vietlife.authservice.controller.AuthController.refreshToken(..))
    """
    )
    fun authLog(joinPoint: ProceedingJoinPoint): Any? {
        logger.info("AuthLogAspect: Intercepted method - ${joinPoint.signature}")
        val traceId = requestUtils.getTraceId() ?: java.util.UUID.randomUUID()
        var userId = requestUtils.getUserId()
        var siteId = requestUtils.getSiteId()
        val metadata = requestUtils.getMetadata()?.let { jacksonObjectMapper.writeValueAsString(it) }
        val resource = requestUtils.getRequestURI()
        
        // Try to extract userId and siteId from JWT token if not available in headers (for logout/refresh)
        if (userId == null || siteId == null) {
            try {
                val authHeader = requestUtils.getHeader("Authorization")
                if (authHeader != null && authHeader.startsWith("Bearer ", ignoreCase = true)) {
                    val token = authHeader.substring(7)
                    // Parse JWT token to extract userId and siteId
                    // JWT format: header.payload.signature
                    val parts = token.split(".")
                    if (parts.size == 3) {
                        try {
                            // Decode payload (base64url)
                            val payload = parts[1]
                            // Add padding if needed
                            val paddedPayload = when (payload.length % 4) {
                                0 -> payload
                                2 -> "$payload=="
                                3 -> "$payload="
                                else -> payload
                            }
                            val decoded = java.util.Base64.getUrlDecoder().decode(paddedPayload)
                            val payloadJson = String(decoded, Charsets.UTF_8)
                            val claims = jacksonObjectMapper.readValue(payloadJson, Map::class.java) as Map<*, *>
                            
                            // Extract userId from subject (sub claim)
                            val subject = claims["sub"]?.toString()
                            if (subject != null && userId == null) {
                                try {
                                    userId = UUID.fromString(subject)
                                } catch (ex: Exception) {
                                    logger.debug("Could not parse userId from JWT subject: $subject")
                                }
                            }
                            
                            // Extract siteId from claims
                            val siteIdValue = claims["siteId"]
                            if (siteIdValue != null && siteId == null) {
                                try {
                                    val siteIdStr = when (siteIdValue) {
                                        is String -> siteIdValue
                                        is UUID -> siteIdValue.toString()
                                        else -> siteIdValue.toString()
                                    }
                                    siteId = UUID.fromString(siteIdStr)
                                } catch (ex: Exception) {
                                    logger.debug("Could not parse siteId from JWT: $siteIdValue")
                                }
                            }
                        } catch (ex: Exception) {
                            logger.debug("Could not parse JWT token payload: ${ex.message}")
                        }
                    }
                }
            } catch (ex: Exception) {
                logger.debug("Could not extract userId/siteId from JWT token: ${ex.message}")
            }
        }
        
        // Get IP address
        val ipAddress = (RequestContextHolder.getRequestAttributes() as? org.springframework.web.context.request.ServletRequestAttributes)
            ?.request?.let { req ->
                req.getHeader("X-Forwarded-For")?.split(",")?.firstOrNull()?.trim()
                    ?: req.getHeader("X-Real-IP")
                    ?: req.remoteAddr
            }

        // Set traceId to MDC and RequestContextHolder
        MDC.put("trace_id", traceId.toString())
        MDC.put("service_name", serviceName)
        MDC.put("user_id", userId?.toString())
        MDC.put("site_id", siteId?.toString())
        MDC.put("metadata", metadata)

        val className = AopUtils.getTargetClass(joinPoint.target)
        val methodSignature = joinPoint.signature as MethodSignature
        val method = methodSignature.method
        val methodGenericString = method.toGenericString()
        val methodName = method.name

        // Extract action type from method name
        val action = when {
            methodName.contains("login", ignoreCase = true) -> "LOGIN"
            methodName.contains("logout", ignoreCase = true) -> "LOGOUT"
            methodName.contains("refresh", ignoreCase = true) -> "REFRESH_TOKEN"
            else -> "AUTH"
        }

        logger.info("AuthLogAspect: Logging authentication event - Method: $methodGenericString, Resource: $resource, Action: $action")
        val startTime = System.currentTimeMillis()
        var response: Any? = null
        var errorMessage: String? = null
        var status: Int = HttpStatus.OK.value()
        var finalUserId: UUID? = userId
        var finalSiteId: UUID? = siteId
        try {
            response = joinPoint.proceed()
            // Extract status from BaseResponse if available
            status = when (response) {
                is BaseResponse<*> -> response.status
                else -> HttpStatus.OK.value()
            }
            
            // Extract userId and siteId from response if not available in headers (e.g., login)
            if (finalUserId == null || finalSiteId == null) {
                try {
                    when (response) {
                        is BaseResponse<*> -> {
                            val data = response.data
                            if (data != null) {
                                // Try to extract from LoginResponse using reflection
                                val dataClass = data::class.java
                                
                                // Check if it has 'user' field (LoginResponse structure)
                                val userField = dataClass.declaredFields.find { it.name == "user" }
                                if (userField != null) {
                                    userField.isAccessible = true
                                    val userObj = userField.get(data)
                                    if (userObj != null) {
                                        val userClass = userObj::class.java
                                        
                                        // Get userId from user object
                                        val userIdField = userClass.declaredFields.find { it.name == "userId" }
                                        if (userIdField != null && finalUserId == null) {
                                            userIdField.isAccessible = true
                                            finalUserId = userIdField.get(userObj) as? UUID
                                        }
                                        
                                        // Get siteId from user object
                                        val siteIdField = userClass.declaredFields.find { it.name == "siteId" }
                                        if (siteIdField != null && finalSiteId == null) {
                                            siteIdField.isAccessible = true
                                            finalSiteId = siteIdField.get(userObj) as? UUID
                                        }
                                    }
                                }
                            }
                        }
                    }
                } catch (ex: Exception) {
                    logger.debug("Could not extract userId/siteId from response: ${ex.message}")
                }
            }
            
            return response
        } catch (ex: Exception) {
            errorMessage = ex.message
            status = HttpStatus.INTERNAL_SERVER_ERROR.value()
            throw ex
        } finally {
            val endTime = System.currentTimeMillis()
            val auditLog = AuditLogDTO().apply {
                timestamp = Instant.now()
                this@apply.serviceName = this@AuthLogAspect.serviceName
                this.userId = finalUserId
                this.traceId = traceId
                this.siteId = finalSiteId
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
                    val auditLogJson = jacksonObjectMapper.writeValueAsString(auditLog)
                    logger.debug("AuthLogAspect: Sending audit log to Kafka - Topic: $AUDIT_LOG_KAFKA_TOPIC, Method: $methodGenericString")
                    
                    // Gửi message với timeout ngắn để không block
                    val future: CompletableFuture<SendResult<String, Any>> = 
                        kafkaTemplate.send(AUDIT_LOG_KAFKA_TOPIC, auditLogJson)
                    
                    future.whenComplete { result, ex ->
                        if (ex != null) {
                            logger.error("AuthLogAspect: Failed to send audit log to Kafka - Method: $methodGenericString", ex)
                        } else {
                            logger.debug("AuthLogAspect: Audit log sent successfully - Topic: ${result?.recordMetadata?.topic()}, Partition: ${result?.recordMetadata?.partition()}, Offset: ${result?.recordMetadata?.offset()}")
                        }
                    }
                } catch (ex: Exception) {
                    // Catch tất cả exception để không ảnh hưởng đến luồng chính
                    logger.error("AuthLogAspect: Exception while sending audit log to Kafka - Method: $methodGenericString", ex)
                }
            }
        }

    }
}
