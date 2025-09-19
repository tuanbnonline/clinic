package vn.vietlife.paraclinicalservice.business.service

import org.springframework.stereotype.Service
import vn.vietlife.paraclinicalservice.business.entity.ServiceResultHeader
import vn.vietlife.paraclinicalservice.business.exception.ServiceResultHeaderNotFoundException
import vn.vietlife.paraclinicalservice.business.repository.ServiceResultHeaderRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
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

    fun createServiceResultHeader(entity: ServiceResultHeader): ServiceResultHeader {
        return entity.apply {
            code = generateCode(serviceCode = "serviceCode")
            serviceResultHeaderRepository.save(this)
        }
    }

    fun updateServiceResultHeader(id: UUID, entity: ServiceResultHeader): ServiceResultHeader {
        getById(id)
        return entity.apply {
            serviceResultHeaderRepository.save(this)
        }
    }


    private fun generateCode(serviceCode: String): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("cls_service_result_header")}".padStart(5, '0')
        return "${serviceCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("cls_service_result_header")
        }
    }

}