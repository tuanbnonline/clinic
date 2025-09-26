package vn.vietlife.outpatientservice.business.lis.specimen

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.lis.entity.Specimen
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.HBUTestResultSearch
import vn.vietlife.outpatientservice.business.lis.screen.specimen_receiption.SpecimenReceptionResponse
import vn.vietlife.outpatientservice.business.lis.screen.pending_specimen_collection.PendingSpecimenCollectionSearch
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import vn.vietlife.utils.exception.NotFoundException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*


@Service
class SpecimenService(
    private val specimenRepository: SpecimenRepository,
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
        return "${date}-${current.toString().padStart(5, '0')}"
    }


    fun findBySid(sid: String): Specimen =
        specimenRepository.findBySid(sid).orElseThrow { NotFoundException("sid.notFound", "sid.notFound") }

    fun findByRegisterOrderId(registerOrderId: UUID): Specimen =
        specimenRepository.findByRegisterOrderId(registerOrderId)
            .orElseThrow { NotFoundException("registerOrderId.notFound", "registerOrderId not found") }

    fun searchTestResult(searchModel: HBUTestResultSearch, pageable: Pageable) =
        specimenRepository.searchTestResult(searchModel, pageable)

    fun findAllBarcodeBySid(sid: String): List<String> {
        return findBySid(sid).barcode!!
    }


}
