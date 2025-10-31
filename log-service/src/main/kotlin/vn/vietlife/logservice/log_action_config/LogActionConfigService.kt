package vn.vietlife.logservice.log_action_config

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.log_util.LogActionConfig
import vn.vietlife.log_util.LogActionConfigRepository
import vn.vietlife.utils.exception.NotFoundException

@Service
class LogActionConfigService(private val logActionConfigRepository: LogActionConfigRepository) {

    fun search(searchModel: SearchModel, pageable: Pageable): Page<LogActionConfig> {
        return logActionConfigRepository.findAllBySearchModel(searchModel, pageable)
    }

    fun getById(logActionConfigId: String): LogActionConfig {
        return logActionConfigRepository.findById(logActionConfigId).orElseThrow {
            NotFoundException("logActionConfig.notFound", "Không tìm thấy LogActionConfig với id: $logActionConfigId")
        }
    }

    @Transactional
    fun update(logActionConfigId: String, request: LogActionConfigRequest): LogActionConfig {
        val entity = getById(logActionConfigId)
        entity.isActive = request.isActive!!
        return entity
    }

    fun trace(logActionConfigId: String) {

    }

}
