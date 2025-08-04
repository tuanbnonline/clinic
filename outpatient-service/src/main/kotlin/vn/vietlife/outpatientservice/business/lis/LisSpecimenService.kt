package vn.vietlife.outpatientservice.business.lis

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.lis.lis_test_result.SpecimenReceptionResponse
import vn.vietlife.outpatientservice.business.lis.lis_test_result.WaitingTestSearch
import vn.vietlife.outpatientservice.business.lis.entity.Specimen
import vn.vietlife.outpatientservice.business.lis.lis_test_result.CompleteServiceSearch
import vn.vietlife.outpatientservice.business.lis.lis_test_result.CompleteServiceSearchResponse
import vn.vietlife.outpatientservice.business.register.exception.SpecimenNotFoundException
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import vn.vietlife.utils.exception.NotFoundException
import java.time.LocalDate
import java.time.format.DateTimeFormatter


@Service
class LisSpecimenService(
    private val lisSpecimenRepository: LisSpecimenRepository,
    private val seqGenerateTableService: SeqGenerateTableService
) {
    fun saveAll(entities: List<Specimen>): List<Specimen> {
        return lisSpecimenRepository.saveAll(entities)
    }

    fun getNextSid(): String {
        val seq = seqGenerateTableService.getByTableRegisterOrder()
        val current = seq.currentSeq;
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        return "$date-${current.toString().padStart(5, '0')}"
    }

    fun waitingTestSearch(searchModel: WaitingTestSearch, pageable: Pageable) =
        lisSpecimenRepository.searchWaitingTest(searchModel, pageable)

    fun findSpecimenReceptionBySid(sid: String): SpecimenReceptionResponse =
        lisSpecimenRepository.findSpecimenReception(sid)
            .orElseThrow { SpecimenNotFoundException("sid.notFound", "sid not found") }

    fun findBySidAndIsDeletedFalseAndIsActiveTrue(sid: String) =
        lisSpecimenRepository.findBySidAndIsDeletedFalseAndIsActiveTrue(sid)

    fun findSpecimenReception(sid: String) = lisSpecimenRepository.findSpecimenReception(sid)
    fun findByRegisterOrderId(registerOrderId: Long): Specimen? =
        lisSpecimenRepository.findByRegisterOrderId(registerOrderId)
            .orElseThrow { NotFoundException("registerOrderId.notFound", "registerOrderId not found") }


}
