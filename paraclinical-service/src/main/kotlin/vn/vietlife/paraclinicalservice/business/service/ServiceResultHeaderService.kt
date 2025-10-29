package vn.vietlife.paraclinicalservice.business.service

import jakarta.persistence.Table
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.core.constant.ServiceType
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultHeaderNotFoundException
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultHeaderRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.exception.NotFoundException
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class ServiceResultHeaderService(
    private val serviceResultHeaderRepository: ServiceResultHeaderRepository,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
) {

    fun getById(id: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findByIdAndIsDeletedAndIsActive(id)
            ?: throw ServiceResultHeaderNotFoundException("notFound", "Không tìm thấy kết quả")
    }

    fun getByRegisterServiceId(registerServiceId: UUID): ServiceResultHeader {
        return serviceResultHeaderRepository.findByRegisterServiceIdAndIsDeletedAndIsActive(registerServiceId)
            ?: throw ServiceResultHeaderNotFoundException("notFound", "Không tìm thấy kết quả")
    }

    fun save(entity: ServiceResultHeader): ServiceResultHeader {
        return serviceResultHeaderRepository.save(entity)
    }

    fun createServiceResultHeader(
        entity: ServiceResultHeader,
        serviceTypeCode: ServiceType? = null,
    ): ServiceResultHeader {
        return entity.apply {
            code = generateCode(serviceTypeCode = serviceTypeCode?.code ?: "")
            serviceResultHeaderRepository.save(this)
        }
    }

    fun updateServiceResultHeader(id: UUID, entity: ServiceResultHeader): ServiceResultHeader {
        getById(id)
        return entity.apply {
            serviceResultHeaderRepository.save(this)
        }
    }


    fun generateCode(serviceTypeCode: String): String {
        val tableName = ServiceResultHeader::class.java.getAnnotation(Table::class.java)?.name
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq: String =
            "${jpaUtils.getCurrentSeqByTableName("${tableName}_${serviceTypeCode.lowercase()}")}".padStart(
                5,
                '0'
            )
        return "${serviceTypeCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("${tableName}_${serviceTypeCode.lowercase()}")
        }
    }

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

}