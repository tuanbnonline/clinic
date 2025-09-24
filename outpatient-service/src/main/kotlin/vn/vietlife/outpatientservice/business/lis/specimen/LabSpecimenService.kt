package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.lis.entity.Specimen
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.HBUTestResultSearch
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.TestResultSearchResponse
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.SpecimenReceptionResponse
import vn.vietlife.outpatientservice.business.lis.lis_test_result.dto.WaitingTestSearch
import vn.vietlife.outpatientservice.business.register.exception.SpecimenNotFoundException
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import vn.vietlife.utils.exception.NotFoundException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*


@Service
class LabSpecimenService(
    private val specimenRepository: LabSpecimenRepository,
    private val seqGenerateTableService: SeqGenerateTableService
) {
    fun saveAll(entities: List<Specimen>): List<Specimen> {
        return specimenRepository.saveAll(entities)
    }

    fun getNextSid(): String {
        val seq = seqGenerateTableService.getByTableName("sid")
        val current = seq.currentSeq
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        return "${date}_${current.toString().padStart(5, '0')}"
    }

    fun waitingTestSearch(searchModel: WaitingTestSearch, pageable: Pageable) =
        specimenRepository.searchWaitingTest(searchModel, pageable)

    fun findSpecimenReceptionBySid(sid: String): SpecimenReceptionResponse =
        specimenRepository.findSpecimenReception(sid)
            .orElseThrow { NotFoundException("sid.notFound", "sid not found") }

    fun findBySid(sid: String): Specimen =
        specimenRepository.findBySid(sid).orElseThrow { NotFoundException("sid.notFound", "sid.notFound") }

    fun findSpecimenReception(sid: String) = specimenRepository.findSpecimenReception(sid)

    fun findByRegisterOrderId(registerOrderId: UUID): Specimen =
        specimenRepository.findByRegisterOrderId(registerOrderId)
            .orElseThrow { NotFoundException("registerOrderId.notFound", "registerOrderId not found") }

    fun searchTestResult(searchModel: HBUTestResultSearch, pageable: Pageable) =
        specimenRepository.searchTestResult(searchModel, pageable)

    fun findAllBarcodeBySid(sid: String): List<String> {
        return findBySid(sid).barcode!!
    }


}
