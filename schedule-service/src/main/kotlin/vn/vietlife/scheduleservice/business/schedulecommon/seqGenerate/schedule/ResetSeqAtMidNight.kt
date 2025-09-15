package vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.schedule

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.service.SeqGenerateTableService
import vn.vietlife.scheduleservice.constant.CronExpressions

@Component
class ResetSeqAtMidNight(
    private val seqGenerateTableService: SeqGenerateTableService,
) {
    @Scheduled(cron = CronExpressions.EVERY_DAY_AT_MIDNIGHT)
    fun resetSeqAtMidNight() {
        val seqs = seqGenerateTableService.getAllEntityNeedResetMidNight()
        seqGenerateTableService.saveAll(seqs.map {
            it.currentSeq = 0
            it
        })
    }
}