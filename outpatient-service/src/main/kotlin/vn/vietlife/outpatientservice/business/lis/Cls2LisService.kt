package vn.vietlife.outpatientservice.business.lis

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import vn.vietlife.minio.services.impl.MinioServiceImpl
import vn.vietlife.outpatientservice.business.event.Cls2LisServiceSentEvent
import vn.vietlife.utils.feign.LisClient

@Service
class Cls2LisService(
    val lisClient: LisClient,
    val objectMapper: ObjectMapper
) {
    val logger: Logger = LoggerFactory.getLogger(Cls2LisService::class.java)

    @EventListener
    @Async
    fun onCls2LisServiceSentEvent(event: Cls2LisServiceSentEvent) {
        try {
            val json = objectMapper.writeValueAsString(event)
            lisClient.sendToLis(json)
        } catch (e: Exception) {
            logger.error(e.message, e)
        }

    }
}
