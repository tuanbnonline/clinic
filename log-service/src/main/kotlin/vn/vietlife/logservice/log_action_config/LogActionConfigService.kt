package vn.vietlife.logservice.log_action_config

import com.fasterxml.jackson.databind.ObjectMapper
import org.redisson.api.RedissonClient
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.log_util.LOG_ACTION_CONFIG_TRACE_ADDED
import vn.vietlife.log_util.LOG_ACTION_CONFIG_TRACE_REMOVED
import vn.vietlife.log_util.LogActionConfig
import vn.vietlife.log_util.LogActionConfigRepository
import vn.vietlife.utils.exception.NotFoundException
import java.util.UUID

@Service
class LogActionConfigService(
    private val logActionConfigRepository: LogActionConfigRepository,
    private val redissonClient: RedissonClient,
    private val objectMapper: ObjectMapper
) {

//    fun search(searchModel: SearchModel, pageable: Pageable): Page<LogActionConfig> {
//        return logActionConfigRepository.findAllBySearchModel(searchModel, pageable)
//    }

    fun getById(logActionConfigId: UUID): LogActionConfig {
        return logActionConfigRepository.findById(logActionConfigId).orElseThrow {
            NotFoundException("logActionConfig.notFound", "Không tìm thấy LogActionConfig với id: $logActionConfigId")
        }
    }

    @Transactional
    fun update(logActionConfigId: UUID, request: LogActionConfigRequest): LogActionConfig {
        val entity = getById(logActionConfigId)
        if (request.isActive != null && entity.isActive != request.isActive) {
            entity.isActive = request.isActive!!
            if (!entity.isActive) {
                entity.isTrace = false
                disableTrace(listOf(logActionConfigId))
            }
        }
        return entity
    }

    @Transactional
    fun enableTrace(logActionConfigIds: List<UUID>) {
        val entities = logActionConfigRepository.findAllById(logActionConfigIds)
        entities.forEach { entity ->
            entity.isTrace = true
        }

        val topic = redissonClient.getTopic(LOG_ACTION_CONFIG_TRACE_ADDED)
        topic.publish(objectMapper.writeValueAsString(logActionConfigIds))
    }

    fun disableTrace(logActionConfigIds: List<UUID>) {
        val entities = logActionConfigRepository.findAllById(logActionConfigIds)
        entities.forEach { entity ->
            entity.isTrace = false
        }
        val topic = redissonClient.getTopic(LOG_ACTION_CONFIG_TRACE_REMOVED)
        topic.publish(objectMapper.writeValueAsString(logActionConfigIds))
    }

}
