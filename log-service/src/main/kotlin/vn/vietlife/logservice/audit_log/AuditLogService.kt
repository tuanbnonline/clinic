package vn.vietlife.logservice.audit_log

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service
import vn.vietlife.logservice.entity.AuditLog

@Service
class AuditLogService(
    private val jacksonObjectMapper: ObjectMapper,
    private val auditLogRepository: AuditLogRepository,
) {
    private val logger = LoggerFactory.getLogger(AuditLogService::class.java)

    @KafkaListener(
        topics = ["audit-log"],
        groupId = "audit-log-group",
        batch = "true",
        containerFactory = "auditLogListenerContainerFactory"
    )
    fun onMessage(logs: List<String>) {
        try {
            logger.info("Received ${logs.size} audit logs from Kafka topic: audit-log")

            val entities = logs.mapIndexed { index, logJson ->
                try {
                    jacksonObjectMapper.readValue(logJson, AuditLog::class.java)
                } catch (ex: Exception) {
                    logger.error("Failed to deserialize audit log at index $index: $logJson", ex)
                    throw ex
                }
            }

            logger.debug("Deserialized ${entities.size} audit log entities")

            val saved = auditLogRepository.saveAll(entities)
            logger.info("Successfully saved ${saved.size} audit logs to database")
        } catch (ex: Exception) {
            logger.error("Error processing audit logs from Kafka. Logs count: ${logs.size}", ex)
            throw ex // Re-throw để trigger retry mechanism
        }
    }
}