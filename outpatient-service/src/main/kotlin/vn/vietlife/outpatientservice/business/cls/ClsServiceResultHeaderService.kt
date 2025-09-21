package vn.vietlife.outpatientservice.business.cls

import org.springframework.stereotype.Service
import vn.vietlife.outpatientservice.business.cls.entity.ClsServiceResultHeaderStatus
import vn.vietlife.outpatientservice.business.cls.entity.ServiceResultHeader
import vn.vietlife.outpatientservice.business.lis.hematology_biochemistry_urinalysis.ResultHeaderPatientDTO
import vn.vietlife.outpatientservice.business.register.service.SeqGenerateTableService
import vn.vietlife.utils.exception.NotFoundException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*


@Service
class ClsServiceResultHeaderService(
    private val seqGenerateTableService: SeqGenerateTableService,
    private val clsServiceResultHeaderRepository: ClsServiceResultHeaderRepository
) {
    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): ServiceResultHeader {
        return clsServiceResultHeaderRepository.findFirstByRegisterOrderNumber(registerOrderNumber).orElseThrow {
            NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound")
        }
    }

    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader> {
        return clsServiceResultHeaderRepository.findAllByRegisterOrderId(registerOrderId)
    }

    fun findFirstByRegisterOrderId(registerOrderId: UUID): ServiceResultHeader {
        return clsServiceResultHeaderRepository.findFirstByRegisterOrderId(registerOrderId).orElseThrow {
            NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound")
        }
    }

    fun getNextCode(): String {
        val seq = seqGenerateTableService.getByTableClass(ServiceResultHeader::class.java)
        val current = seq.currentSeq
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        return "$date-${current.toString().padStart(5, '0')}"
    }

    fun save(serviceResultHeader: ServiceResultHeader): ServiceResultHeader {
        serviceResultHeader.code = getNextCode()
        return clsServiceResultHeaderRepository.save(serviceResultHeader)
    }

    fun saveAll(entities: List<ServiceResultHeader>): List<ServiceResultHeader> {
        entities.forEach {
            it.code = getNextCode()
        }
        return clsServiceResultHeaderRepository.saveAll(entities)
    }


    fun findById(resultHeaderId: UUID): ServiceResultHeader {
        return clsServiceResultHeaderRepository.findById(resultHeaderId).orElseThrow {
            NotFoundException(
                "serviceResultHeader.notFound",
                "serviceResultHeader.notFound",
            )
        }
    }

    fun findBySid(sid: String): ServiceResultHeader {
        return clsServiceResultHeaderRepository.findBySid(sid).orElseThrow {
            NotFoundException(
                "serviceResultHeader.notFound",
                "serviceResultHeader by SID notFound",
            )
        }
    }

    fun findServiceResultHeaderStatus(): Map<String, String> {
        return ClsServiceResultHeaderStatus.entries.associate { it.name to it.value }
    }

    fun findPatientDTOByRegisterOrderId(registerOrderId: UUID): ResultHeaderPatientDTO {
        return clsServiceResultHeaderRepository.findPatientDTOByRegisterOrderId(registerOrderId).orElseThrow {
            throw NotFoundException("registerOrder.notFound", "registerOrder.notFound")
        }
    }

    fun findHBUServiceResultHeaderStatus(): Map<String, String> {
        return listOf(
            ClsServiceResultHeaderStatus.RECEIVED,
            ClsServiceResultHeaderStatus.PROCESSING,
            ClsServiceResultHeaderStatus.CONFIRMED,
            ClsServiceResultHeaderStatus.COMPLETE,
            ClsServiceResultHeaderStatus.CANCEL
        ).associate { it.name to it.value }
    }


    fun findOtherServiceResultHeaderStatus(): Map<String, String> {
        return listOf(
            ClsServiceResultHeaderStatus.RECEIVED,
            ClsServiceResultHeaderStatus.PROCESSING,
            ClsServiceResultHeaderStatus.CONFIRMED,
            ClsServiceResultHeaderStatus.COMPLETE,
            ClsServiceResultHeaderStatus.CANCEL
        ).associate { it.name to it.value }
    }
}
