package vn.vietlife.adminservice.business.schedule.seqgenerate

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import vn.vietlife.adminservice.constant.CronExpressions

@Component
class ResetSeqAtMidNight(
    private val seqGenerateTableService: ScheduleSeqResetService,
) {
    @Scheduled(cron = CronExpressions.EVERY_DAY_AT_MIDNIGHT)
    @SchedulerLock(name = "resetSeqGenerateAtMidnight", lockAtLeastFor = "1m", lockAtMostFor = "10m")
    fun resetSeqAtMidNight() {
        val seqs = seqGenerateTableService.getAllEntityNeedResetMidNight()
        seqGenerateTableService.saveAll(seqs.map {
            it.currentSeq = 0
            it
        })
    }
}
