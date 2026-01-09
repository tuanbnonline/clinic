package vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.entity.SeqGenerateTable
import vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.repository.SeqGenerateTableRepository

@Service
class SeqGenerateTableService(
    private val seqGenerateTableRepository: SeqGenerateTableRepository,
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