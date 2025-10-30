package vn.vietlife.business.his_lis

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.context.event.EventListener
import org.springframework.http.HttpStatus
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import vn.vietlife.business.event.LisTestResult2HisEvent
import vn.vietlife.utils.exception.OperationException
import vn.vietlife.utils.feign.OutpatientClient
import vn.vietlife.utils.feign.ParaclinicalClient

@Component
class LisTestResult2HisService(
    val objectMapper: ObjectMapper,
    val paraclinicalClient: ParaclinicalClient
) {
    val logger: Logger = LoggerFactory.getLogger(LisTestResult2HisService::class.java)

    @EventListener
    @Async
    fun onCls2LisServiceSentEvent(event: LisTestResult2HisEvent) {
        try {
            val json = objectMapper.writeValueAsString(event)
            paraclinicalClient.sendLisTestResult2His(json).run {
                if (status != HttpStatus.OK.value())
                    throw OperationException("sendLisTestResult2His", message!!)
            }
        } catch (e: Exception) {
            logger.error(e.message, e)
        }
    }
}