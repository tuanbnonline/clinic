package vn.vietlife.pharmaservice.business.pharmaStandard.service

import org.modelmapper.ModelMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.SearchServicePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.request.ServicePharmaStandardRequest
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.ServicePharmaStandardProjection
import vn.vietlife.pharmaservice.business.pharmaStandard.dto.response.ServicePharmaStandardResponse
import vn.vietlife.pharmaservice.business.pharmaStandard.entity.ServicePharmaStandard
import vn.vietlife.pharmaservice.business.pharmaStandard.exception.StoragePharmaStandardNotFoundException
import vn.vietlife.pharmaservice.business.pharmaStandard.repository.ServicePharmaStandardRepository
import vn.vietlife.utils.RequestUtils
import vn.vietlife.utils.jpa.JpaUtils
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

@Service
@Transactional
class ServicePharmaStandardService(
    private val servicePharmaStandardDetailService: ServicePharmaStandardDetailService,
    private val servicePharmaStandardRepository: ServicePharmaStandardRepository,
    private val modelMapper: ModelMapper,
    private val requestUtils: RequestUtils,
    private val jpaUtils: JpaUtils,
) {
    fun createServicePharmaStandard(request: ServicePharmaStandardRequest): ServicePharmaStandard {
        val general = modelMapper.map(request.general, ServicePharmaStandard::class.java).apply {
            code = generateCode()
        }
        servicePharmaStandardRepository.save(general)
        servicePharmaStandardDetailService.saveAll(general, request)
        return general
    }

    fun updateServicePharmaStandard(id: UUID, body: ServicePharmaStandardRequest): ServicePharmaStandard {
        val general = getById(id)
        general.apply {
            name = body.general?.name
            scope = body.general?.scope
            serviceId = body.general?.serviceId
            isActive = body.general?.isActive
            note = body.general?.note
        }
        servicePharmaStandardRepository.save(general)
        servicePharmaStandardDetailService.deleteAllByServicePharmaStandardId(id)
        servicePharmaStandardDetailService.saveAll(general, body)
        return general
    }

    fun search(search: SearchServicePharmaStandardRequest, pageable: Pageable): Page<ServicePharmaStandardProjection> {
        return servicePharmaStandardRepository.search(search, pageable)
    }

    fun getByIdDetail(id: UUID): ServicePharmaStandardResponse {
        val rs = ServicePharmaStandardResponse()
        val general = getById(id)
        modelMapper.map(general, rs.general)
        rs.details = servicePharmaStandardDetailService.findByServicePharmaStandardId(id)
        return rs
    }

    fun getById(id: UUID): ServicePharmaStandard {
        return servicePharmaStandardRepository.findByIdAndIsDeleted(id)
            ?: throw StoragePharmaStandardNotFoundException("notFound", "Không tìm thấy định mức dược")
    }

    fun deleteServicePharmaStandard(id: UUID): ServicePharmaStandard {
        return getById(id).apply {
            isDeleted = true
            servicePharmaStandardRepository.save(this)
        }
    }

    private fun generateCode(): String {
        val now = LocalDate.now()
        val dateCode = now.format(DateTimeFormatter.ofPattern("yyMMdd"))
        val fixCode = "DMVTDV"
        val seq: String = "${jpaUtils.getCurrentSeqByTableName("service_pharma_standard")}".padStart(2, '0')
        return "${fixCode}.${dateCode}${seq}".also {
            jpaUtils.increaseSeqByTableName("service_pharma_standard")
        }
    }

    fun getByServiceAndPharmaStandard(serviceId: UUID, pharmaId: UUID): ServicePharmaStandardProjection? {
        return servicePharmaStandardRepository.findByServiceIdAndPharmaId(serviceId, pharmaId)

    }

    fun getDetailByService(serviceId: UUID): List<ServicePharmaStandardProjection>? {
        return servicePharmaStandardRepository.findByServiceId(serviceId)

    }


}