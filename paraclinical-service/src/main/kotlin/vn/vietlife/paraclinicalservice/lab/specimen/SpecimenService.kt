package vn.vietlife.paraclinicalservice.lab.specimen

import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.lab.entity.Specimen
import vn.vietlife.paraclinicalservice.lab.routine.RoutineTestResultLabSearch
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*


@Service
class SpecimenService(
    private val specimenRepository: SpecimenRepository,
    private val specimenTestRepository: SpecimenTestRepository,
    private val jpaUtils: JpaUtils
) {
    val DELIMITER = "-"
    fun saveAll(entities: List<Specimen>): List<Specimen> {
        return specimenRepository.saveAll(entities)
    }

    fun getNextSid(): String {
        val seq = jpaUtils.getCurrentSeqByTableName("sid")
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))

        return "${date}-${seq.toString().padStart(5, '0')}".also {
            jpaUtils.increaseSeqByTableName("sid")
        }
    }

    fun getFirstBarcodeBySid(sid: String): String {
        return "${sid}${DELIMITER}1"
    }

    fun getNextBarcodeBySid(sid: String): String {
        //suffix: 240606-00123-1,240606-00123-2 ->[1,2]
        val specimen = findBySid(sid)
        val max = specimen.barcode!!.map {
            it.split(DELIMITER).getOrNull(1)?.toIntOrNull() ?: 0
        }.maxOf { it }
        return "${sid}${DELIMITER}${max + 1}"
    }


    fun findBySid(sid: String): Specimen =
        specimenRepository.findBySid(sid).orElseThrow { NotFoundException("sid.notFound", "sid.notFound") }

    fun findByRegisterOrderId(registerOrderId: UUID): Specimen =
        specimenRepository.findByRegisterOrderId(registerOrderId)
            .orElseThrow { NotFoundException("registerOrderId.notFound", "registerOrderId not found") }

    fun findSampleTypeNameByCategoryId(id: UUID): String =
        specimenRepository.findSampleTypeNameByCategoryId(id)
            .orElseThrow { NotFoundException("sampleType.notFound", "sampleType not found") }

    fun findAllBarcodeBySid(sid: String): List<String> {
        return findBySid(sid).barcode!!
    }
}
