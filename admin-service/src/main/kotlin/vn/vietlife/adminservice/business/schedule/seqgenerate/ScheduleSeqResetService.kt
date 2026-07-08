package vn.vietlife.adminservice.business.schedule.seqgenerate

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ScheduleSeqResetService(
    private val seqGenerateTableRepository: ScheduleSeqResetRepository,
) {
    private final val resetEveryDayAtMidNight =
        listOf(
            "register",
            "service_result_header_cdha",
            "service_result_header_pttt",
            "service_result_header_tdcn",
            "payment_transaction_pharma",
            "payment_transaction_service",
            "register_order_follow_up_appointment"
        )

    fun getAllEntityNeedResetMidNight(): List<SeqGenerateTable> {
        return seqGenerateTableRepository.findAllByTableNameIn(resetEveryDayAtMidNight)
    }

    @Transactional
    fun saveAll(entities: List<SeqGenerateTable>): MutableList<SeqGenerateTable> {
        return seqGenerateTableRepository.saveAll(entities)
    }
}
