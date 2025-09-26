package vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.service

import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.entity.SeqGenerateTable
import vn.vietlife.scheduleservice.business.schedulecommon.seqGenerate.repository.SeqGenerateTableRepository

@Service
class SeqGenerateTableService(
    private val seqGenerateTableRepository: SeqGenerateTableRepository,
) {
    private final val resetEveryDayAtMidNight =
        listOf(
            "register",
            "patient",
            "service_result_header_cdha",
            "service_result_header_pttt",
            "service_result_header_tdcn"
        )


    fun getAllEntityNeedResetMidNight(): List<SeqGenerateTable> {
        return seqGenerateTableRepository.findAllByTableNameIn(resetEveryDayAtMidNight)
    }

    @Transactional
    fun saveAll(entities: List<SeqGenerateTable>): MutableList<SeqGenerateTable> {
        return seqGenerateTableRepository.saveAll(entities)
    }
}