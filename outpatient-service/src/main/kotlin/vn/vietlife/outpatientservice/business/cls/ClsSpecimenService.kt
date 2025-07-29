package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.dto.SpecimenReceptionResponse
import vn.vietlife.outpatientservice.business.cls.dto.WaitingTestSearch
import vn.vietlife.outpatientservice.business.cls.entity.Specimen
import vn.vietlife.outpatientservice.business.register.exception.SpecimenNotFoundException
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@Service
class ClsSpecimenService(
    private val clsSpecimenRepository: ClsSpecimenRepository,
    private val seqGenerateTableService: SeqGenerateTableService
) {
    fun saveAll(entities: List<Specimen>): List<Specimen> {
        return clsSpecimenRepository.saveAll(entities)
    }

    fun getNextSid(): String {
        val seq = seqGenerateTableService.getByTableRegisterOrder()
        val current = seq.currentSeq;
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        return "$date-${current.toString().padStart(5, '0')}"
    }

    fun waitingTestSearch(searchModel: WaitingTestSearch, pageable: Pageable) =
        clsSpecimenRepository.searchWaitingTest(searchModel, pageable)

    fun findSpecimenReceptionBySid(sid: String): SpecimenReceptionResponse =
        clsSpecimenRepository.findSpecimenReception(sid)
            .orElseThrow { SpecimenNotFoundException("sid.notFound", "sid not found") }

    fun findBySidAndIsDeletedFalseAndIsActiveTrue(sid: String) =
        clsSpecimenRepository.findBySidAndIsDeletedFalseAndIsActiveTrue(sid)

    fun findSpecimenReception(sid: String) = clsSpecimenRepository.findSpecimenReception(sid)
}
