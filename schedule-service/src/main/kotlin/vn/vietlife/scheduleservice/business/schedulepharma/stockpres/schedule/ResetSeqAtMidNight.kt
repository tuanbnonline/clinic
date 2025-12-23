package vn.vietlife.scheduleservice.business.schedulepharma.stockpres.schedule

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import vn.vietlife.scheduleservice.constant.CronExpressions
import vn.vietlife.utils.feign.common.PharmaClient

@Component
class StockPresScheduled(
    private val pharmaClient: PharmaClient,
) {
    private val logger = LoggerFactory.getLogger(StockPresScheduled::class.java)

    @Scheduled(cron = CronExpressions.EVERY_DAY_AT_MIDNIGHT)
    fun resetSeqAtMidNight() {
        while (true) {
            try {
                val response = pharmaClient.removePendingPres()
                if (response.status == HttpStatus.OK.value()) {
                    break
                } else {
                    logger.error("Không thể tự động chuyển các đơn thuốc đang chờ sang đang lấy", response.message)
                }
            } catch (e: Exception) {
                logger.error("Không thể tự động chuyển các đơn thuốc đang chờ sang đang lấy", e)
                throw e
            }
        }
    }
}