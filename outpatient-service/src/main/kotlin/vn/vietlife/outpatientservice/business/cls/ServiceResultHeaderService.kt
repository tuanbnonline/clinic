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
class ServiceResultHeaderService(
    private val seqGenerateTableService: SeqGenerateTableService,
    private val serviceResultHeaderJdbcTemplate: ServiceResultHeaderJdbcTemplate,
    private val serviceResultHeaderRepository: ServiceResultHeaderRepository
) {
    fun findFirstByRegisterOrderNumber(registerOrderNumber: String): ServiceResultHeader {
        return serviceResultHeaderRepository.findFirstByRegisterOrderNumber(registerOrderNumber).orElseThrow {
            NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound")
        }
    }

    fun findAllByRegisterOrderId(registerOrderId: UUID): List<ServiceResultHeader> {
        return serviceResultHeaderRepository.findAllByRegisterOrderId(registerOrderId)
    }

    fun findFirstByRegisterOrderId(registerOrderId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findFirstByRegisterOrderId(registerOrderId).orElseThrow {
            NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound")
        }
    }

    fun getNextCode(serviceTypeCode: String): String {
        val seq = seqGenerateTableService.getByTableClass(ServiceResultHeader::class.java)
        val current = seq.currentSeq
        seqGenerateTableService.saveSeqGenerateTable(seq.apply { currentSeq++ })
        val date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyMMdd"))
        return "${serviceTypeCode}.$date${current.toString().padStart(5, '0')}"
    }

    fun save(serviceResultHeader: ServiceResultHeader): ServiceResultHeader {
//        serviceResultHeader.code = getNextCode()
        return serviceResultHeaderRepository.save(serviceResultHeader)
    }

    fun saveAll(entities: List<ServiceResultHeader>): List<ServiceResultHeader> {
//        entities.forEach {
//            it.code = getNextCode()
//        }
        return serviceResultHeaderRepository.saveAll(entities)
    }


    fun findById(resultHeaderId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findById(resultHeaderId).orElseThrow {
            NotFoundException(
                "serviceResultHeader.notFound",
                "serviceResultHeader.notFound",
            )
        }
    }

    fun findServiceResultHeaderStatus(): Map<String, String> {
        return ClsServiceResultHeaderStatus.entries.associate { it.name to it.value }
    }

    fun findPatientDTOByRegisterOrderId(registerOrderId: UUID): ResultHeaderPatientDTO {
        return serviceResultHeaderRepository.findPatientDTOByRegisterOrderId(registerOrderId).orElseThrow {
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

    fun findAllResultHeaderIdByBarcode(barcode: String): List<UUID> {
        return serviceResultHeaderJdbcTemplate.findAllResultHeaderIdByBarcode(barcode);
    }

    fun findPrintResultHeaderByResultHeaderId(resultHeaderId: UUID): PrintResultHeaderProjection {
        return serviceResultHeaderRepository.findPrintResultHeaderByResultHeaderId(resultHeaderId)
            .orElseThrow { NotFoundException("ClsServiceResultHeader.notFound", "ClsServiceResultHeader.notFound") }
    }
}
