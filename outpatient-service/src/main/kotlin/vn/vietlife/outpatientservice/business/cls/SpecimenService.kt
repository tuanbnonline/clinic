package vn.vietlife.outpatientservice.business.cls

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.lis_test_result.SpecimenReceptionResponse
import vn.vietlife.outpatientservice.business.cls.lis_test_result.WaitingTestSearch
import vn.vietlife.outpatientservice.business.cls.entity.Specimen
import vn.vietlife.outpatientservice.business.register.exception.SpecimenNotFoundException
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import vn.vietlife.utils.exception.NotFoundException
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@Service
class SpecimenService(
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
    fun findByRegisterOrderId(registerOrderId: Long): Specimen? =
        clsSpecimenRepository.findByRegisterOrderId(registerOrderId)
            .orElseThrow { NotFoundException("registerOrderId.notFound", "registerOrderId not found") }
}
