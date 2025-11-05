package vn.vietlife.logservice.audit_log

import com.fasterxml.jackson.databind.ObjectMapper
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service
import vn.vietlife.logservice.entity.AuditLog

@Service
class AuditLogService(
    private val jacksonObjectMapper: ObjectMapper,
    private val auditLogRepository: AuditLogRepository,
) {
    @KafkaListener(
        topics = ["audit-log"],
        groupId = "audit-log-group",
        batch = "true",
        containerFactory = "auditLogListenerContainerFactory"
    )
    fun onMessage(record: ConsumerRecord<String, List<String>>) {
        val logs = record.value()
        val entities = logs.map {
            jacksonObjectMapper.readValue(it, AuditLog::class.java)
        }
        auditLogRepository.saveAll(entities)
    }
}