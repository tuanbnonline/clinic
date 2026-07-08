package vn.vietlife.adminservice.business.schedule.stockpres

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import vn.vietlife.adminservice.constant.CronExpressions
import vn.vietlife.utils.feign.common.PharmaClient

@Component
class StockPresScheduled(
    private val pharmaClient: PharmaClient,
) {
    private val logger = LoggerFactory.getLogger(StockPresScheduled::class.java)

    @Scheduled(cron = CronExpressions.EVERY_DAY_AT_MIDNIGHT)
    @SchedulerLock(name = "stockPresRemovePendingAtMidnight", lockAtLeastFor = "1m", lockAtMostFor = "10m")
    fun resetSeqAtMidNight() {
        try {
            val response = pharmaClient.removePendingPres()
            if (response.status != HttpStatus.OK.value()) {
                logger.error("Không thể tự động chuyển các đơn thuốc đang chờ sang đang lấy", response.message)
            }
        } catch (e: Exception) {
            logger.error("Không thể tự động chuyển các đơn thuốc đang chờ sang đang lấy", e)
            throw e
        }
    }
}
