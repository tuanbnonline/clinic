package vn.vietlife.logservice.audit_log

import org.apache.kafka.clients.consumer.ConsumerRecord
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service

@Service
class AuditLogService {
    @KafkaListener(
        topics = ["audit-log"],
        groupId = "audit-log-group",
        batch = "true",
        containerFactory = "auditLogListenerContainerFactory"
    )
    fun onMessage(record: ConsumerRecord<String, List<String>>) {
        val event = record.value()
//        processEvent(event) // nếu chỗ này throw exception
    }
}