package vn.vietlife.outpatientservice.business.cls

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.entity.ClsSpecimen
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@Service
class ClsSpecimenService(
    private val clsSpecimenRepository: ClsSpecimenRepository,
    private val seqGenerateTableService: SeqGenerateTableService
) {
    fun saveAll(entities: List<ClsSpecimen>): List<ClsSpecimen> {
        return clsSpecimenRepository.saveAll(entities)
    }

    fun getNextSid(): String {
        val seq = seqGenerateTableService.getByTableRegisterOrder()
        val current = seq.currentSeq;
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        return "$date-${current.toString().padStart(5, '0')}"
    }
}
