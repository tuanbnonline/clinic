package vn.vietlife.logservice.action_log

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Service
import vn.vietlife.logservice.entity.ActionLog

@Service
class ActionLogService(
    private val jacksonObjectMapper: ObjectMapper,
    private val actionLogRepository: ActionLogRepository,
) {
    private val logger = LoggerFactory.getLogger(ActionLogService::class.java)

    @KafkaListener(
        topics = ["action-log"],
        groupId = "action-log-group",
        batch = "true",
        containerFactory = "actionLogListenerContainerFactory"
    )
    fun onMessage(logs: List<String>) {
        try {
            logger.info("Received ${logs.size} action logs from Kafka topic: action-log")

            val entities = logs.mapIndexed { index, logJson ->
                try {
                    jacksonObjectMapper.readValue(logJson, ActionLog::class.java)
                } catch (ex: Exception) {
                    logger.error("Failed to deserialize action log at index $index: $logJson", ex)
                    throw ex
                }
            }

            logger.debug("Deserialized ${entities.size} action log entities")

            val saved = actionLogRepository.saveAll(entities)
            logger.info("Successfully saved ${saved.size} action logs to database")
        } catch (ex: Exception) {
            logger.error("Error processing action logs from Kafka. Logs count: ${logs.size}", ex)
            throw ex // Re-throw để trigger retry mechanism
        }
    }
}
